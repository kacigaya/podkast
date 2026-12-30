<div align="center">

<picture><source media="(prefers-color-scheme: dark) and (max-width: 640px)" srcset="assets/readme/dark/banner-m.svg"><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/banner.svg"><source media="(max-width: 640px)" srcset="assets/readme/light/banner-m.svg"><img src="assets/readme/light/banner.svg" alt="Podkast: podcasts for Android, with no account" width="100%"></picture>

<a href="#build"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/btn-build.svg"><img src="assets/readme/light/btn-build.svg" alt="Build from source"></picture></a>
<a href="https://github.com/kacigaya/podkast/issues"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/btn-issues.svg"><img src="assets/readme/light/btn-issues.svg" alt="Report a problem"></picture></a>

<picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/badge-adfree.svg"><img src="assets/readme/light/badge-adfree.svg" alt="No ads"></picture>
<picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/badge-tracking.svg"><img src="assets/readme/light/badge-tracking.svg" alt="No tracking"></picture>
<picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/badge-m3e.svg"><img src="assets/readme/light/badge-m3e.svg" alt="Material 3 Expressive"></picture>
<picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/badge-gpl.svg"><img src="assets/readme/light/badge-gpl.svg" alt="GPL-3.0"></picture>

</div>

Podkast is an open-source podcast app for Android. It finds shows through Apple Podcasts or their RSS feed, and plays them online or offline.

> [!NOTE]
> Podkast is a modified version of [podium](https://github.com/aimok04/podium) by aimok04 and contributors. The changes started on December 30, 2026, from podium 1.0.0-alpha09. They include the name, the application ID, the logo, and the design.

<h2 id="features"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-features.svg"><img src="assets/readme/light/h-features.svg" alt="Features"></picture></h2>

<picture><source media="(prefers-color-scheme: dark) and (max-width: 640px)" srcset="assets/readme/dark/features-m.svg"><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/features.svg"><source media="(max-width: 640px)" srcset="assets/readme/light/features-m.svg"><img src="assets/readme/light/features.svg" alt="Features: discover podcasts, offline downloads, lists and queue, Android Auto, sync, and private by design" width="100%"></picture>

<details>
<summary><b>All features</b></summary>

- Search Apple Podcasts and browse its charts by topic and country, or add a show with its RSS feed.
- Download episodes by hand or automatically for each podcast. Podkast can delete them after some time, or once you played them.
- Make your own lists of podcasts and episodes, next to Favorites and Hear later. The queue holds what plays next.
- Continue an episode where you stopped, and see your listening history.
- Change the playback speed, set a sleep timer or a time to stop, and choose how far the seek buttons jump.
- Skip the start and the end of each episode of a podcast.
- Get a notification for new episodes, and choose how often Podkast checks for them.
- Control roaming and mobile data for updates and downloads.
- Sync subscriptions and play states with gpodder.net or the Nextcloud app [nextcloud-gpodder](https://github.com/thrillfall/nextcloud-gpodder).
- Import and export subscriptions as OPML, and back up or restore the database.
- Hold an episode to play, queue, download, or save it, and select several downloads to delete them together.
- Light and dark themes, with Material You colors on Android 12 and later, and colors from the podcast artwork. You can choose the theme and the app language in the settings.
- Offers new versions from GitHub.
- English, French, German, Italian, Spanish, and Turkish.

</details>

<h2 id="install"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-install.svg"><img src="assets/readme/light/h-install.svg" alt="Install"></picture></h2>

Download the APK from the [latest release](https://github.com/kacigaya/podkast/releases/latest) and open it on your phone. The app then offers new versions itself. You can also [build it from source](#build).

| Requirement | Version |
|---|---|
| Android | 8.0 or later |
| gpodder.net account or Nextcloud server (optional) | For sync only |

<h2 id="podium"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-podium.svg"><img src="assets/readme/light/h-podium.svg" alt="Move from podium"></picture></h2>

Podkast installs next to podium and shares no data with it. To move your data:

1. In podium, open the settings, then **Database and Backup**, and tap **Export database**.
2. In Podkast, open the same page and tap **Restore database**.
3. Select the backup file, then restart the app.

- The restore replaces all data that is already in Podkast.
- The backup holds everything except the settings, so set up sync again.

<h2 id="sync"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-sync.svg"><img src="assets/readme/light/h-sync.svg" alt="Set up sync"></picture></h2>

1. In Podkast, open the settings, then **Synchronization**, and turn on **Enable synchronization**.
2. Select **gpodder.net** or **Nextcloud**, and check the address of the server.
3. Tap **Log in**. For gpodder.net, enter your username and password first.

Nextcloud needs the [nextcloud-gpodder](https://github.com/thrillfall/nextcloud-gpodder) app on the server.

<h2 id="build"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-build.svg"><img src="assets/readme/light/h-build.svg" alt="Build from source"></picture></h2>

Requirements: JDK 21 and the Android SDK with platform `android-37.2` and build-tools `36.0.0`. Set `sdk.dir` in `local.properties`, or set `ANDROID_HOME`.

```sh
git clone https://github.com/kacigaya/podkast.git
cd podkast
./gradlew assembleDebug
```

The debug APK is in `app/build/outputs/apk/debug/`.

<details>
<summary><b>Technical specifications</b></summary>

- **Core platform**: Kotlin 2.5.0, AGP 9.5.3, JDK 21. Compile SDK 37.2, min SDK 26 (Android 8.0).
- **UI & design**: Jetpack Compose, Material 3 Expressive (`material3` 1.5.0), and Navigation 3. Dynamic color (Material You) on Android 12+, brand colors from the seed `#FFC83D` otherwise. The theme, the Allo typeface, and most components come from [kit](https://github.com/kacigaya/kit).
- **Podcasts**: the iTunes Search API and the Apple charts, without a key. [RSS Parser](https://github.com/prof18/RSS-Parser) reads the feeds.
- **Playback**: Media3 ExoPlayer, with a media library session for Android Auto.
- **Storage**: Room and DataStore, with WorkManager for updates and downloads.
- **Network and images**: Ktor over OkHttp, and Coil 3.

</details>

<details>
<summary><b>Project structure and releases</b></summary>

- Code: `app` is the only module. In `app.podkast`, `api` has the data sources, `background` has playback and workers, and `ui` has the screens.
- Releases: a commit on `main` that starts with `release:` runs `deploy.yaml`. It signs the APK with the key in the repository secrets, and makes a draft GitHub release with the checksum that the in-app updates need.
- Website: `site` has the [download page](https://kacigaya.github.io/podkast/). `pages.yml` deploys it after a change to the page and after each release.
- README images: `uv run tools/readme-art.py` builds the images in `assets/readme/`. Run it after a change to their texts, the colors, or the logo.

</details>

<h2 id="privacy"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-privacy.svg"><img src="assets/readme/light/h-privacy.svg" alt="Privacy"></picture></h2>

- No ads, no analytics, and no Podkast account.
- Podkast has no server. It contacts Apple Podcasts, the hosts of the feeds, images, and episodes of your podcasts, and your sync server.
- Release builds ask GitHub for a new version, at most once a day after each successful check.
- To stop all requests to Apple Podcasts, turn on **Disable usage of Apple Podcasts API** in the privacy settings. You can still add shows with their RSS feed.

The full policy is in [PRIVACY.md](PRIVACY.md).

<h2 id="faq"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-faq.svg"><img src="assets/readme/light/h-faq.svg" alt="FAQ"></picture></h2>

- **Do I need an API key or an account?** No. An account is only for sync.
- **Can I add a podcast that is not on Apple Podcasts?** Yes. Add it with the address of its RSS feed.
- **Can I move from another podcast app?** Yes, if it exports OPML. Import the file in **Database and Backup**.
- **Can I install Podkast next to podium?** Yes. The apps have different IDs and share no data.

<h2 id="credits"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-credits.svg"><img src="assets/readme/light/h-credits.svg" alt="Credits"></picture></h2>

Podkast is based on [podium](https://github.com/aimok04/podium) by aimok04, whose authors wrote most of this app and its translations.

The app text and the README images use the [Allo](https://allo.joshpuckett.me/) typeface by Josh Puckett, under the SIL Open Font License 1.1 ([licenses/Allo-OFL.txt](licenses/Allo-OFL.txt)). The icons in this README are Material Symbols, under the Apache License 2.0.

Podkast is licensed under the **GNU General Public License v3.0** ([LICENSE](LICENSE)), like podium. Podkast is not affiliated with podium, Apple, gpodder.net, or Nextcloud.

In the app, Settings > About > Licenses lists the libraries with their licenses.
