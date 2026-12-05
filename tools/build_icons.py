"""Builds the app's Jiggicons pack: icons, their motion and their sounds (docs/icons.md).

Jiggicons are licensed per person and may not be shared, and this repository is public, so the
pack never goes into it. With your licence key stored once by `npx jiggicons login` (or set in
JIGGICONS_LICENSE_KEY), run:

    python tools/build_icons.py

It fetches each icon the app uses in the Jiggicons mobile format (the drawing as rigged layers,
the motion baked frame by frame, and the sounds as WAVs: the same data `npx jiggicons add
--format swift` downloads), caches it in build/jiggicons/, and writes:

    app/src/iconpack/java/.../IconPack.kt     every icon's rig, as data for ui/components/Jiggicons.kt
    app/src/iconpack/assets/jiggicons/*.ogg   their sounds (Ogg Vorbis via ffmpeg, or the WAVs)

Both are git-ignored. Gradle builds with them when they exist; without them the app uses its own
hand-drawn icons and plain sounds (app/src/iconpack-fallback/).
"""
import argparse
import base64
import json
import os
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile
import urllib.error
import urllib.parse
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parent.parent
PACK = ROOT / "app/src/iconpack"
OUT = PACK / "java/com/imposter/party/ui/components/IconPack.kt"
SOUNDS = PACK / "assets/jiggicons"
CACHE = ROOT / "build/jiggicons"
API = os.environ.get("JIGGICONS_API", "https://jiggicons.com").rstrip("/")

# The app's icon name -> Jiggicons id. Every icon is drawn in the duotone style.
ICONS = {
    "back": "chevron-left",
    "plus": "add",
    "minus": "subtract",
    "close": "dismiss",
    "arrow-right": "arrow-right",
    "lock": "lock",
    "eye-off": "eye-off",
    "info": "info",
    "check": "checkmark",
    "trophy": "trophy",
    "play": "play",
    "pause": "pause",
    "reset": "arrow-counterclockwise",
    "timer": "timer",
    "vault": "flashcards",
    "scores": "podium",
    "settings": "settings",
    "home": "home",
    "edit": "edit",
    "trash": "delete",
    "eye": "eye",
    "chevron": "chevron-right",
    "users": "people-team",
    "mask": "incognito",
    "grid": "grid",
    "gauge": "gauge",
    "shuffle": "arrow-shuffle",
    "sparkle": "sparkle",
    "crown": "crown",
    "volume": "speaker",
    "vibrate": "phone-vibrate",
    "waves": "waves",
    "smile": "emoji-smile-slight",
    "shield": "shield",
    "chat": "comment",
    "ballot": "vote",
    "database": "database",
    "star": "star",
    "flag": "flag",
    "hand": "hand-wave",
    "phone": "phone",
}
# These also get a solid version, "<name>.solid": the selected tab, Play and the imposter tokens.
SOLID = ["home", "vault", "scores", "settings", "play", "mask"]
# Jiggicons draw a 1.5 line; the app's heavy type wants a chunkier one. Bare-stroke glyphs sit
# alone in big round buttons, so they get heavier still.
WEIGHT = 4 / 3
HEAVY = {"plus": 1.8, "minus": 1.8, "close": 1.8, "back": 1.8, "chevron": 1.8, "arrow-right": 1.7, "check": 1.9}
CHANNELS = ("x", "y", "r", "sx", "sy", "o")
CAPS = {"butt": "StrokeCap.Butt", "round": "StrokeCap.Round", "square": "StrokeCap.Square"}
JOINS = {"miter": "StrokeJoin.Miter", "round": "StrokeJoin.Round", "bevel": "StrokeJoin.Bevel"}


def licence_key():
    """The key `npx jiggicons login` stored, or JIGGICONS_LICENSE_KEY (which wins), as the CLI reads it."""
    key = os.environ.get("JIGGICONS_LICENSE_KEY", "").strip()
    if key:
        return key
    base = os.environ.get("XDG_CONFIG_HOME") or (os.environ.get("APPDATA") if os.name == "nt" else None)
    config = pathlib.Path(base or pathlib.Path.home() / ".config") / "jiggicons" / "config.json"
    try:
        return json.loads(config.read_text("utf-8")).get("key")
    except (OSError, ValueError):
        return None


def fetch(icon_id, key, refresh):
    cached = CACHE / f"{icon_id}.json"
    if cached.exists() and not refresh:
        return json.loads(cached.read_text("utf-8"))
    headers = {"User-Agent": "gets-build-icons"}
    if key:
        headers["Authorization"] = "Bearer " + key
    url = f"{API}/api/registry/{urllib.parse.quote(icon_id)}?format=mobile"
    try:
        with urllib.request.urlopen(urllib.request.Request(url, headers=headers), timeout=30) as response:
            body = response.read()
    except urllib.error.HTTPError as error:
        detail = error.read().decode("utf-8", "replace")[:200]
        hint = "" if key else " (no licence key: run `npx jiggicons login` or set JIGGICONS_LICENSE_KEY)"
        sys.exit(f"{icon_id}: {error.code} {detail}{hint}")
    data = json.loads(body)
    if data.get("format") != "jiggicons-mobile":
        sys.exit(f"{icon_id}: unexpected format {data.get('format')!r}")
    CACHE.mkdir(parents=True, exist_ok=True)
    cached.write_bytes(body)
    return data


def num(x):
    x = round(float(x), 4)
    return f"{x:g}f"


def node_kt(node, weight):
    """One node of a variant's drawing as a call to the builders in Jiggicons.kt."""
    if "g" in node:
        children = ", ".join(node_kt(child, weight) for child in node["g"])
        if "layer" in node:
            ox, oy = node["origin"]
            return f"group({int(node['layer'])}, {num(ox)}, {num(oy)}, {children})"
        return f"plain({children})"
    d = node["d"]
    if not re.fullmatch(r"[0-9A-Za-z .,\-]+", d):
        raise ValueError("unexpected characters in path data")
    if node.get("stroke"):
        if node["stroke"] != "c":
            raise ValueError(f"multi-colour stroke {node['stroke']}")
        args = [f'"{d}"', num(float(node.get("sw", 1)) * weight)]
        if node.get("cap", "round") != "round":
            args.append(f"cap = {CAPS[node['cap']]}")
        if node.get("join", "round") != "round":
            args.append(f"join = {JOINS[node['join']]}")
        return f"line({', '.join(args)})"
    if node.get("fill", "c") != "c":
        raise ValueError(f"multi-colour fill {node.get('fill')}")
    args = [f'"{d}"']
    if float(node.get("fo", 1)) != 1:
        args.append(f"alpha = {num(node['fo'])}")
    if node.get("rule") == "evenodd":
        args.append("evenOdd = true")
    return f"fill({', '.join(args)})"


def layer_kt(layer):
    unknown = set(layer) - set(CHANNELS)
    if unknown:
        raise ValueError(f"unknown motion channels {sorted(unknown)}")
    args = [f"{name} = floatArrayOf({', '.join(num(v) for v in layer[name])})" for name in CHANNELS if name in layer]
    return f"JiggLayer({', '.join(args)})"


def rig_kt(key, data, style, weight):
    icon = data["icon"]
    variant = icon["variants"][style]
    if variant.get("masks"):
        raise ValueError(f"{icon['id']} {style}: masks aren't supported")
    layers = icon["motion"].get(variant.get("motion", "outline")) or icon["motion"].get("outline") or []
    nodes = ",\n                ".join(node_kt(n, weight) for n in variant["nodes"])
    sound = variant.get("sound")
    return (
        f'JiggRig(\n            "{key}", {int(icon["ms"])}, {int(icon["fps"])}, {json.dumps(sound) if sound else "null"},\n'
        f"            layers = listOf({', '.join(layer_kt(l) for l in layers)}),\n"
        f"            nodes = listOf(\n                {nodes},\n            ),\n        )"
    )


def prop(key):
    parts = re.split(r"[-.]", key)
    return parts[0] + "".join(p.capitalize() for p in parts[1:])


def write_sound(name, wav, ffmpeg):
    """Ogg Vorbis (about a fourteenth of the size) when ffmpeg is at hand, else the WAV as it came."""
    if ffmpeg:
        with tempfile.TemporaryDirectory() as scratch:
            source = pathlib.Path(scratch) / "in.wav"
            source.write_bytes(wav)
            done = subprocess.run([ffmpeg, "-v", "error", "-y", "-i", str(source), "-c:a", "libvorbis", "-q:a", "4", str(SOUNDS / f"{name}.ogg")])
            if done.returncode == 0:
                return
    (SOUNDS / f"{name}.wav").write_bytes(wav)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--refresh", action="store_true", help="fetch again instead of using build/jiggicons")
    args = parser.parse_args()
    key = licence_key()

    data = {icon_id: fetch(icon_id, key, args.refresh) for icon_id in sorted(set(ICONS.values()))}
    wanted = [(name, "duotone", icon) for name, icon in ICONS.items()] + [(f"{name}.solid", "solid", ICONS[name]) for name in SOLID]

    entries, bodies, sounds = [], [], {}
    for name, style, icon in wanted:
        bodies.append(f"    private val {prop(name)} by lazy {{\n        {rig_kt(name, data[icon], style, HEAVY.get(name, WEIGHT))}\n    }}")
        entries.append(f'        "{name}" -> {prop(name)}')
        sound = data[icon]["icon"]["variants"][style].get("sound")
        if sound:
            sounds[sound] = base64.b64decode(data[icon]["sounds"][sound])

    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(
        f"""// GENERATED by tools/build_icons.py from a licensed copy of Jiggicons. Do not edit.
// Never commit this file: the Jiggicons licence doesn't allow sharing the icons, their motion or
// their sounds, and this folder is git-ignored for that reason (docs/icons.md).
package com.imposter.party.ui.components

import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector

/** Jiggicons by Adrian Abelarde, used under licence. Keys are the app's icon names. */
internal object IconPack {{
    fun rig(key: String): JiggRig? = when (key) {{
{chr(10).join(entries)}
        else -> null
    }}

    operator fun get(key: String): ImageVector? = rig(key)?.vector

{chr(10).join(bodies)}
}}
""",
        encoding="utf-8",
    )

    shutil.rmtree(SOUNDS, ignore_errors=True)
    SOUNDS.mkdir(parents=True)
    ffmpeg = shutil.which("ffmpeg")
    for name, wav in sorted(sounds.items()):
        write_sound(name, wav, ffmpeg)
    print(f"Wrote {len(wanted)} icons to {OUT.relative_to(ROOT)} and {len(sounds)} sounds to {SOUNDS.relative_to(ROOT)}"
          f"{'' if ffmpeg else ' (WAV: install ffmpeg for files about 14x smaller)'}. Git-ignored; never commit them.")


if __name__ == "__main__":
    main()
