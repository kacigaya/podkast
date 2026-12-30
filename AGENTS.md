# AGENTS.md

Podkast: an Android podcast app in Kotlin and Jetpack Compose. It is based on [podium](https://github.com/aimok04/podium) 1.0.0-alpha09 and does not share its Git history, so port an upstream fix by hand.

## Facts

- One Gradle module, `app`. The package is `app.podkast` and the application ID is `io.github.kacigaya.podkast`. The debug ID ends with `.debug`, so never build a class name from `context.packageName`.
- The database stays named `podiumDB`, because a podium backup holds that file name and must restore in Podkast.
- The logo path is in `assets/logo.svg`, `ic_launcher_foreground.xml` and `ic_notification_icon.xml`. `fastlane/metadata/android/en-US/images/icon.png` is a render of it. After a logo change, also run the README image script.
- Podcast search and charts use the Apple Podcasts API, without a key.
- Keep `LICENSE` (GPL-3.0) and the podium credit in the README and in the settings.
- `.github/workflows/deploy.yaml` releases to Google Play and GitHub when a commit on `main` starts with `release:`. It needs repository secrets.

## Commands

```sh
./gradlew assembleDebug        # debug APK, JDK 17
uv run tools/readme-art.py     # README images in assets/readme/
```
