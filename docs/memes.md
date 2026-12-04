# Meme reactions

When the group gets it wrong, the app shows a "MALI!" card with a Taglish
caption:

| Trigger | When |
| --- | --- |
| `WRONG_VOTE` | The vote eliminates a civilian |
| `WRONG_GUESS` | An eliminated imposter's final guess misses |

Turn it off with **Settings → Meme reactions** (`AppSettings.memeReactions`,
on by default).

## Captions

Captions are original lines in `ui/memes/MemeReactions.kt` (`MemeCaptions`).
They riff on well-known Pinoy internet phrases ("Sana all", "Mahiya naman
kayo", "walang kanin", "delulu"). Add more freely; don't use anyone's real
name.

## Adding your own meme images

The repo ships **no meme images**. Most memes on Pinterest, Facebook and
TikTok are other people's photos or screenshots of real people, so we can't
redistribute them in the source code. For your own copy of the app:

1. Save `.jpg`, `.png` or `.webp` files into `app/src/main/assets/memes/`.
   Any filename works. Keep each under ~500 KB so the APK stays small.
2. Build the APK. `MemePicker` finds every image in that folder and shows a
   random one with a random caption.

The folder is git-ignored (except `.gitkeep`), so your images go into your APK
but never into the repository. Images are bundled at build time, so this still
works offline. Animated GIFs show only their first frame.

## Why the app doesn't fetch memes online

The app has no `INTERNET` permission ([ADR 0003](adr/0003-offline-only-no-internet-permission.md)).
Facebook and TikTok also block automated scraping behind login walls and don't
allow it in their terms. So memes come only from captions in the code and
images you add yourself.
