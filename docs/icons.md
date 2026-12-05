# Icons and their sounds (Jiggicons)

The app's icons are [Jiggicons](https://jiggicons.com) by Adrian Abelarde:
duotone for everyday icons, solid for the selected tab, the Play button and the
imposter tokens. Tapping a control with an icon plays that icon's own motion
(its parts spring and settle in about a second) and its sound, a short stereo
cue. Reduce motion keeps the sound and drops the motion; **Settings → Sound**
turns the sounds off.

## The icons are not in this repository

The Jiggicons licence doesn't allow publishing the icons in a public
repository, and this one is public. So the icons, their motion and their
sounds are generated into `app/src/iconpack/`, which is git-ignored. Never
commit it or attach it to an issue. The APK includes them, which the licence
allows: it lets you "ship them inside your apps and sites". That covers the
public release APK too.

A fresh clone has no pack. The build then uses
`app/src/iconpack-fallback/`: the app's own hand-drawn icons and the plain tap
sounds. Everything else works the same.

## Building the pack

1. Store your licence key once (it's in the Polar customer portal, under your
   purchase): `npx jiggicons login`. Or set `JIGGICONS_LICENSE_KEY`.
2. Run `python tools/build_icons.py`. For each icon the app uses, it fetches
   the Jiggicons mobile format (the drawing as rigged layers, the motion baked
   frame by frame, and the sounds as WAVs, the same data
   `npx jiggicons add --format swift` downloads). It caches the responses in
   `build/jiggicons/`, then writes `IconPack.kt` and the sounds as Ogg Vorbis.
   The Ogg files need `ffmpeg` on your PATH; without it the tool keeps the WAVs,
   which are about 14 times bigger.
3. Build as usual. Gradle uses the pack whenever `app/src/iconpack/` exists.

Add `--refresh` to fetch again, for example after a Jiggicons update.

## Choosing an icon

The `ICONS` table at the top of `tools/build_icons.py` maps each of the app's
icon names to a Jiggicons id (find ids with `npx jiggicons search <words>`).
To add an icon:

1. Add it to `ICONS` (and to `SOLID` if it needs a solid version).
2. Add it to `ImposterIcons` with a fallback drawing, for builds without the pack.
3. Run the tool again.

Jiggicons draw a 1.5 line. The tool draws it at 2.0 so the icons hold up next
to Nunito Black, and heavier still for bare glyphs that sit alone in round
buttons (plus, minus, close, back, chevrons, check).

## How an icon plays

`ui/components/Jiggicons.kt` holds the runtime, ported from the MIT-licensed
Jiggicons runtime. Each icon is a rig: groups that belong to layers, and for
every layer its x, y, rotation, scale and opacity, baked at 60 frames a second.
Each layer moves about its own origin in the web runtime's order: translate,
then rotate, then scale.

- `AppIcon` draws the rig at its player's current frame, read only while
  drawing, so the motion never recomposes the screen.
- `Feedback.tapIcon` plays the motion and the icon's sound. A new sound cuts
  off the one still ringing, and quick repeated taps play quieter.
- Static places (pills, headers, chips) draw the same icon at rest.

## Licence in short

You may use the icons, their motion and their sounds in unlimited personal and
commercial projects, change them freely, and ship them inside your apps and
sites, with no credit needed. You may not sell, share or give them away as
icons (or as a pack, font, library, plugin or template whose main value is the
icons), publish them in a public package or repository, build a tool that lets
others download or extract them, use them in a logo or trademark, or claim you
made them. The full terms are at <https://jiggicons.com/terms> and
<https://jiggicons.com/docs/license>.
