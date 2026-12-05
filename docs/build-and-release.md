# Build and release

## Toolchain

| Tool | Version |
| --- | --- |
| JDK | 17 or newer (Android Studio's bundled JBR works) |
| Gradle | see `gradle/wrapper/gradle-wrapper.properties` |
| Android Gradle Plugin, Kotlin, libraries | see `gradle/libs.versions.toml` |
| compileSdk | 37.2 (Compose 1.13 needs 37.1+) |
| targetSdk | 37 |
| minSdk | 26 (Android 8.0) |

Bump versions only in `libs.versions.toml`. AGP 9 compiles Kotlin itself
(built-in Kotlin), so there is no `kotlin-android` plugin or `kotlinOptions`
block. The `kotlin` version sets the Kotlin Gradle plugin and the Compose and
serialization compiler plugins.

SDK packages from the command line (the `android` CLI replaces `sdkmanager`):

```sh
android sdk install platforms/android-37.2 build-tools/37.0.0 platform-tools
```

## Common commands

```sh
./gradlew assembleDebug            # debug APK → app/build/outputs/apk/debug/
./gradlew test                     # JVM unit tests
./gradlew connectedAndroidTest     # device tests (emulator/device attached)
./gradlew lint                     # Android lint
./gradlew assembleDebug -Pimposter.allowScreenshots=true   # debug APK without FLAG_SECURE, for UI screenshots
./gradlew assembleRelease          # signed release APK (needs keystore, below)
```

## Signing

The release build reads signing details from `keystore.properties` at the repo
root, which is git-ignored. If the file is absent, `assembleRelease` produces an
unsigned APK.

1. Create a key once:

   ```sh
   keytool -genkeypair -v -keystore imposter-release.jks -alias imposter \
     -keyalg RSA -keysize 4096 -validity 10000 -storetype PKCS12
   ```

2. Create `keystore.properties`:

   ```properties
   storeFile=imposter-release.jks
   storePassword=...
   keyAlias=imposter
   keyPassword=...
   ```

3. `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`
   (R8-minified, about 1.8 MB). Rename it to `GETS.apk` for distribution.
4. Check the signature: `apksigner verify --print-certs app-release.apk`.

The v1.0 key was created on 2026-12-05 as `imposter-release.jks` (PKCS12, RSA
4096, alias `imposter`) at the repo root, with its passwords in
`keystore.properties`. Both are git-ignored. **Back up both files now** (a
password manager plus an offline copy). Release certificate SHA-256:
`0b4a06ffff6143ffd411b46f947e0ea8c129a0a7a5411bb8085ea208c0ca7076`.

**Back up the keystore and passwords** somewhere outside this repo (e.g. a
password manager plus an offline copy). Android will refuse to install an
update signed with a different key; losing it means users must uninstall
(and lose local scores/words) to upgrade.

Never commit `*.jks`, `*.keystore` or `keystore.properties` — `.gitignore`
blocks them.

## Installing the APK

See [install.md](install.md).

## What goes into the APK besides the code

Two git-ignored folders are bundled when they exist:

- `app/src/iconpack/`: the licensed Jiggicons icons and sounds. Build it with
  `python tools/build_icons.py` before a release, or the APK falls back to the
  app's own icons ([icons.md](icons.md)).
- `app/src/main/assets/memes/`: your personal meme images. They're other
  people's photos, so move them out before building an APK for a public
  download, and keep them only in copies you share privately
  ([memes.md](memes.md)).

## Release checklist

- [ ] All unit and device tests pass
- [ ] [Offline/device checklist](testing.md#device-and-offline-checklist-manual-before-each-release) done
- [ ] `versionCode` incremented, `versionName` updated in `app/build.gradle.kts`
- [ ] Jiggicons pack built; personal meme images out for a public APK
- [ ] Release APK signed with the backed-up key
- [ ] APK installed on a real device and a full game played
