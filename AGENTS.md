# AGENTS.md

Podkast: an Android podcast app in Kotlin and Jetpack Compose. It is based on [podium](https://github.com/aimok04/podium) 1.0.0-alpha09 and does not share its Git history, so port an upstream fix by hand.

## Facts

- One Gradle module, `app`. The package is `app.podkast` and the application ID is `io.github.kacigaya.podkast`. The debug ID ends with `.debug`, so never build a class name from `context.packageName`.
- The database stays named `podiumDB`, because a podium backup holds that file name and must restore in Podkast.
- The logo path is in `assets/logo.svg`, `ic_launcher_foreground.xml` and `ic_notification_icon.xml`. `fastlane/metadata/android/en-US/images/icon.png` is a render of it. After a logo change, also run the README image script.
- The interface uses [kit](https://github.com/kacigaya/kit) (`kit-update`, which includes `kit-ui`). Its README has the API and rules. Use `PodkastScreen` for a settings page, and `ImageVector.painter()` for the icons that kit takes.
- `PodkastBrand.kt` is generated. Regenerate it: `uv run https://raw.githubusercontent.com/kacigaya/kit/v0.5.0/tools/gen_color_schemes.py "#FFC83D" app/src/main/java/app/podkast/ui/theme/PodkastBrand.kt`.
- `LocalFloatingMediaPlayerHeight` is the height that the player and the navigation bar cover. Add it to the bottom of each page.
- In-app updates (`App.updates`) need `podkast-<version>.apk` and `SHA256SUMS.txt` in each GitHub release, and a `versionName` such as `0.1.0` or `0.1.0-alpha.1`. Debug builds do not check. Never publish this app on Google Play or F-Droid while it has `kit-update`.
- Podcast search and charts use the Apple Podcasts API, without a key.
- Keep `LICENSE` (GPL-3.0) and the podium credit in the README and in the settings.
- `.github/workflows/deploy.yaml` makes a draft GitHub release when a commit on `main` starts with `release:`. It needs repository secrets.

## Commands

```sh
./gradlew assembleDebug        # debug APK, JDK 21
uv run tools/readme-art.py     # README images in assets/readme/
```
