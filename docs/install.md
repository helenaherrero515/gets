# Installing GETS

GETS is a single APK file. It needs no account or internet, and nothing
is downloaded after installation.

**Requirements:** an Android phone or tablet running Android 8.0 or newer, and about 10 MB of space.

## Install from the APK file

1. Get `GETS.apk` onto the phone: a USB cable, a messaging app sent to
   yourself, Nearby Share/Quick Share, or a memory card.
2. Open the file from the Files app (or the notification after it downloads).
3. Android asks to **allow installs from this source** (for example "Files"
   or "Chrome"). Turn it on, go back, and tap **Install**.
   - Play Protect may warn that it doesn't recognise the developer, because
     the app isn't from the Play Store. Choose **More details → Install
     anyway**.
4. Open **GETS**. The first launch prepares the built-in words, which
   takes a second or two and works in airplane mode.

You can switch "install unknown apps" back off afterwards.

### From a computer, with a cable

```sh
adb install -r GETS.apk
```

## Updating

Install the new `GETS.apk` over the old one. Scores, history, your
custom words and settings are kept. This only works if both APKs are signed
with the same release key (see [build-and-release.md](build-and-release.md#signing)).

If Android says **"App not installed"** or **"package conflicts"**, the new
APK was signed with a different key. You'd have to uninstall first, which
deletes all local data, so rebuild it with the original key instead.

## Uninstalling

Long-press the icon → **App info → Uninstall**. This removes all scores,
history and custom words from the phone; nothing is stored anywhere else.

## Playing

1. **Play** (centre button) → add 3–20 players → choose imposters, category
   and difficulty → **Deal the cards**.
2. Pass the phone. Each player taps **I'm *name*, show me**, reads their card
   privately, then taps **Hide & pass**. Civilians see the word; imposters see
   "You are the Imposter" and a clue.
3. Take turns giving one clue each, then **Start voting**. Everyone votes in
   private.
4. A tie means everyone talks it over and votes again. A caught imposter gets
   one guess at the word to steal the win.

Keep the screen turned away from others while a card is showing. The app
blocks screenshots and hides the card if you leave the app, but it can't stop
someone looking over your shoulder.
