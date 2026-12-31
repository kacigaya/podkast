# AGENTS.md

Podkast: an Android podcast app in Kotlin and Jetpack Compose. It is based on [podium](https://github.com/aimok04/podium) 1.0.0-alpha09 and does not share its Git history, so port an upstream fix by hand.

## Facts

- One Gradle module, `app`. The package is `app.podkast` and the application ID is `io.github.kacigaya.podkast`. The debug ID ends with `.debug`, so never build a class name from `context.packageName`.
- The database stays named `podiumDB`, because a podium backup holds that file name and must restore in Podkast.
- The logo path is in `assets/logo.svg`, `ic_launcher_foreground.xml` and `ic_notification_icon.xml`. `fastlane/metadata/android/en-US/images/icon.png` is a render of it. After a logo change, also run the README image script.
- The interface uses [kit](https://github.com/kacigaya/kit) (`kit-update`, which includes `kit-ui`). Its README has the API and rules. Use `PodkastScreen` for a settings page, and `ImageVector.painter()` for the icons that kit takes.
- `PodkastBrand.kt` is generated. Regenerate it: `uv run https://raw.githubusercontent.com/kacigaya/kit/v0.5.0/tools/gen_color_schemes.py "#FFC83D" app/src/main/java/app/podkast/ui/theme/PodkastBrand.kt`.
- `LocalFloatingMediaPlayerHeight` is the height that the player and the navigation bar cover. Add it to the bottom of each page.
- `AppScaffold` holds the navigation and the player. The player in `ui/player/` is a port from [muzik](https://github.com/kacigaya/muzik): `SheetMorph` moves each part between the mini player and the full player, so give a new shared part a `morphSlot` in both. The player shows the next covers of the queue behind the cover, and not the full-width cover of muzik.
- Use `Cover` for each artwork, and `rememberArtworkScheme` for colors from an artwork.
- `FlatTheme` gives `surfaceContainer` the color of the page, so rows, settings and top bars have no cards. Depth comes from `Cover` shadows (`elevation`), and from bars and sheets. Do not add a tile or a card behind a logo, an icon or a row.
- Put each sheet in `OverPage`, so the page behind it steps back.
- In-app updates (`App.updates`) need `podkast-<version>.apk` and `SHA256SUMS.txt` in each GitHub release, and a `versionName` such as `0.1.0` or `0.1.0-alpha.1`. Debug builds do not check. Never publish this app on Google Play or F-Droid while it has `kit-update`.
- Podcast search and charts use the Apple Podcasts API, without a key.
- Keep `LICENSE` (GPL-3.0) and the podium credit in the README and in the settings.
- `.github/workflows/deploy.yaml` makes a draft GitHub release when a commit on `main` starts with `release:`. Check the files, push the tag `v<version>` on that commit, then publish the draft.
- The release key is `~/.config/podkast/release.jks`, with its passwords in `signing.env`. The repository secrets `KEYSTORE_FILE` (base64) and `SIGNING_*` hold copies. Never replace this key, because phones refuse an update that has another signature.

## Layout

Folders are under `app/src/main/java/app/podkast/`. Tests use the same folders.

- `api/`: `db/` (`model/` has `podcast/`, `episode/`, `list/`), `sync/` (gpodder and Nextcloud share `SyncClient` and `sync/route/`), `apple/`, `rss/`, `opml/`, `download/`.
- `background/`: the player service, `downloads/`, `feeds/`, `notification/`, and the WorkManager classes in `worker/`.
- `manager/`: actions that the interface and the background code share.
- `ui/`: one folder for each feature, with its page, view model and sheets. `component/` has the code that several features use, and it never imports a feature folder.
- Start a page that has a back button with `BackScaffold`, and a paged list with `PagedList`. A podcast page uses `podcastHeader` and `PodcastDetails`. `PodcastEpisodeListItem` is the episode row for each list, except on the page of a podcast, which has `EpisodeCard`.

Android keeps these names on phones, so do not move or rename them: `AppActivity`, the aliases `.Default` and `.Alias`, `background.PlaybackService`, all classes in `background/worker/`, `ui.DeepLink`, `ui.DetailPaneKey`, all keys in `ui/navigation/`, and the settings keys in `ui/settings/`.

## Tests

- `fixtures/ScreenTest.kt` has the shared setup: a database in memory, sample data, `show`, `showPage` and `capture`. Do not close the database in a test, because a screen can still read it.
- `capture` writes to `app/build/outputs/screens/`, and CI uploads it as `screens`. The repository has no reference pictures, so compare the artifacts of two runs after a change in the interface.
- `app/lint-baseline.xml` has the known lint errors. Remove an entry when you fix it.
- CI also installs the minified release build on an emulator and starts it (`tools/smoke.sh`).

## Website

`site/` is the download page, a Next.js static export made with the `android-site` skill. Pages serves it at https://kacigaya.github.io/podkast/ (base path `/podkast`). It needs Node 24 or later.

- Per app: `site/app/config.ts` (all text), `site/app/tokens.css` (colors from `PodkastBrand.kt`), and the logo, which each build copies from `assets/logo.svg`. Keep the other files the same as the template (`site/.template-version`).
- `config.ts` has `screen: null` and `demo: null`, because the repository has no real screenshot or video of the app in use.
- `.github/workflows/pages.yml` deploys on a push to `main` that changes the site or the logo, on each published, edited or deleted release, and on a manual run. Pull requests only test and build.
- The build fails if the newest published release has no APK.

## Commands

```sh
./gradlew assembleDebug        # debug APK, JDK 21
uv run tools/readme-art.py     # README images in assets/readme/

# website, in site/
npm ci && npm test
GITHUB_TOKEN=$(gh auth token) PAGES_BASE_PATH=/podkast npm run build
```
