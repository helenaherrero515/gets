"""Synthesises the app's sound effects into app/src/main/res/raw/*.wav.

Original sounds made from sine tones with pitch glides and soft envelopes, so there is nothing to
license or download. Run `python tools/build_sounds.py` after changing a recipe and commit the WAVs.
"""
import math
import pathlib
import struct
import wave

RATE = 22050
OUT = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/res/raw"


def tone(f0, f1, dur, vol=0.6, attack=0.008, wobble=0.0):
    """One note gliding from f0 to f1 Hz with a quick attack and a smooth decay."""
    n = int(RATE * dur)
    out, phase = [], 0.0
    for i in range(n):
        t = i / n
        f = f0 + (f1 - f0) * t
        if wobble:
            f *= 1 + wobble * math.sin(2 * math.pi * 9 * i / RATE)
        phase += 2 * math.pi * f / RATE
        env = min(1.0, i / (RATE * attack)) * (1 - t) ** 2
        # A little second harmonic makes it rounder, like a toy xylophone.
        out.append(vol * env * (math.sin(phase) + 0.25 * math.sin(2 * phase)) / 1.25)
    return out


def gap(dur):
    return [0.0] * int(RATE * dur)


def seq(*parts):
    out = []
    for p in parts:
        out += p
    return out


SOUNDS = {
    # Soft bubble for any button.
    "sfx_tap": tone(520, 760, 0.07, 0.45),
    # Tiny blip when picking a chip, a tab or a name.
    "sfx_select": tone(880, 1040, 0.05, 0.35),
    # Bubbly pop when a card flips open (same for every role).
    "sfx_pop": seq(tone(300, 900, 0.09, 0.6), tone(900, 1250, 0.06, 0.35)),
    # Two-note "boo-beep" when a vote or guess is locked in.
    "sfx_lock": seq(tone(660, 660, 0.08, 0.5), gap(0.02), tone(990, 990, 0.12, 0.5)),
    # Three chirps when the clue timer ends.
    "sfx_alarm": seq(*[p for _ in range(3) for p in (tone(1320, 1480, 0.09, 0.55), gap(0.05))]),
    # Rising arpeggio for the results screen.
    "sfx_win": seq(tone(523, 523, 0.1, 0.5), tone(659, 659, 0.1, 0.5), tone(784, 784, 0.1, 0.5), tone(1047, 1047, 0.28, 0.55)),
    # Sad wobbly slide for "MALI!".
    "sfx_wrong": seq(tone(440, 330, 0.16, 0.55, wobble=0.03), tone(330, 196, 0.32, 0.55, wobble=0.05)),
    # Quick whoosh-up for dealing the cards and the opening animation.
    "sfx_start": seq(tone(392, 784, 0.12, 0.45), tone(784, 1175, 0.14, 0.5)),
}


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for name, samples in SOUNDS.items():
        with wave.open(str(OUT / f"{name}.wav"), "wb") as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(RATE)
            w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, s)) * 32767)) for s in samples))
        print(f"{name}.wav  {len(samples) / RATE:.2f}s")


if __name__ == "__main__":
    main()
