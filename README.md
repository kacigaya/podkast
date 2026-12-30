<div align="center">

<img src="assets/logo.svg" alt="Podkast logo" width="120">

# Podkast

</div>

Podkast is an open-source podcast app for Android, written in Kotlin with Jetpack Compose and Material 3 Expressive.

> [!NOTE]
> Podkast is a modified version of [podium](https://github.com/aimok04/podium) by aimok04 and contributors. The changes started on December 30, 2026, from podium 1.0.0-alpha09. They include the name, the application ID, and the logo.

## Features

- Download episodes, or turn on auto-download for new ones.
- Make lists of podcasts or episodes.
- Find new podcasts on the Discover tab, powered by Apple Podcasts. It needs no account and no API key.
- Listen in the car with Android Auto.
- Sync subscriptions and play states with [gpodder.net](https://gpodder.net) or [nextcloud-gpodder](https://github.com/thrillfall/nextcloud-gpodder).

## Move from podium

Podkast installs next to podium and shares no data with it. To move your data, make a backup in podium and restore it in Podkast.

## Build

You need JDK 17 and the Android SDK.

```sh
./gradlew assembleDebug
```

## License

[GNU General Public License v3.0](LICENSE), the same as podium.
