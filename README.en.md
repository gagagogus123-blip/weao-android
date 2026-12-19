<p align="center">
  <img src="docs/assets/banner.png" alt="WEAO Companion — unofficial Android client for WEAO" width="100%">
</p>

<h1 align="center">WEAO Companion for Android</h1>

<p align="center">
  Native <b>WhatExpsAre.Online</b> tracker client built with Kotlin + Jetpack Compose.<br>
  Exploit statuses, Roblox versions, comparison, prices and updates in one app.
</p>

<p align="center">
  <a href="https://github.com/gagagogus123-blip/weao-android/releases/latest">
    <img src="https://img.shields.io/github/v/release/gagagogus123-blip/weao-android?style=flat-square&color=22c55e" alt="Latest release">
  </a>
  <a href="https://github.com/gagagogus123-blip/weao-android/releases">
    <img src="https://img.shields.io/github/downloads/gagagogus123-blip/weao-android/total?style=flat-square&color=22c55e" alt="Downloads">
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/license-MIT-blue?style=flat-square" alt="MIT License">
  </a>
  <a href="https://developer.android.com/about/versions/oreo">
    <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+">
  </a>
</p>

<p align="center">
  <a href="https://github.com/gagagogus123-blip/weao-android/releases/latest">
    <img src="https://img.shields.io/badge/Download_APK-22C55E?style=for-the-badge&logo=android&logoColor=white" alt="Download APK">
  </a>
  &nbsp;
  <a href="https://gagagogus123-blip.github.io/weao-android/">
    <img src="https://img.shields.io/badge/Website-0F172A?style=for-the-badge&logo=githubpages&logoColor=white" alt="Website">
  </a>
  &nbsp;
  <a href="README.md">
    <img src="https://img.shields.io/badge/Русский-README-6B7280?style=for-the-badge" alt="Russian README">
  </a>
</p>

> **Unofficial client.** Not affiliated with WEAO, Vienna Softworks or Roblox. Names, logos and data belong to their respective owners. This is an informational tracker — it does not inject into Roblox, bypass anti-cheat or execute scripts.

---

## What is it?

**WEAO Companion** is a native Android app for the public **WhatExpsAre.Online** tracker ([weao.gg](https://weao.gg)). It is not a WebView wrapper: the UI is built with Kotlin and Jetpack Compose, with offline caching, animations, themes and **eight interface languages**.

The app displays exploit statuses, Roblox versions, prices, detection state, recommendations and side-by-side comparison. It does **not sell keys**, include cheats or execute third-party code — it only shows public data and links to authors' sites.

## Features

- **Statuses & detection** — updated/outdated, detected/undetected, UNC/sUNC and detection reason.
- **0–100 recommendation** — category score, section leader and factor breakdown. No safety guarantees.
- **Prices & value** — free/paid, estimated price per day, comparison with the leader.
- **Roblox versions** — Windows, Mac, Android and iOS: current versions, hashes and RDD links.
- **Compare** — two exploits side by side: price, update, detection, keys, UNC/sUNC and features.
- **Swipe deck** — fast card browsing and favorites in full mode.
- **Favorites, history & notes** — stored locally on the device.
- **8 languages.** English, Russian, Spanish, Portuguese, German, French, Turkish and Ukrainian. Every screen, the What's New history, FunPay and the keys-for-rubles section are fully translated. The More tab includes a language picker: follow the system or choose any of the eight languages independently of Android. Your choice is saved; unsupported languages fall back to English.
- **Text size** — Compact 92%, Default 100% and Large 112%. The scale applies instantly across the UI without changing layout spacing, and your choice is saved.
- **Reduce motion** — a dedicated toggle turns off background glow, pulses, floating effects and smooth transitions for a calmer interface. Your choice is saved.
- **Lively UI** — animated recommendation bars, soft card glows, LIVE pulse, search focus, a floating header and springy tab icons.
- **App shortcuts** — long-press the icon to jump to Exploits, Versions, Compare or Swipe deck.
- **Smooth theme switching** — dark, light and AMOLED colors animate instead of snapping.
- **Compare** — VS badge, random pair and a springy response when both exploits are selected.
- **6 color accents** — Emerald, Ocean, Lavender, Amber, Rose and Teal. The accent applies to cards, buttons, chips and navigation, with separate dark, light and AMOLED palettes. Your choice is saved.
- **Themes & modes** — system, dark, light, AMOLED; simple and full UI.
- **In-app updates** — checks the Gist manifest first and falls back to GitHub Releases. Automatic checks wait six hours after a successful check. Manual checks are always available.
- **No WebView** — native Compose UI with smooth transitions and a custom bottom bar.

## Screenshots

| Exploits | Details | Filters |
| --- | --- | --- |
| ![Exploits](screenshots/01-exploits.png) | ![Details](screenshots/03-detail.png) | ![Filters](screenshots/05-filters.png) |

| Roblox versions | Compare | Launch screen |
| --- | --- | --- |
| ![Versions](screenshots/06-versions.png) | ![Compare](screenshots/28-compare.png) | ![Launch](screenshots/25-launch.png) |

| Light theme | What's new | Full mode |
| --- | --- | --- |
| ![Light theme](screenshots/07-light.png) | ![What's new](screenshots/11-whats-new.png) | ![Full mode](screenshots/41-full-mode.png) |

| Español | Türkçe |
| --- | --- |
| ![Español](screenshots/42-languages.png) | ![Türkçe](screenshots/43-turkce.png) |

| Keys for rubles (DE) | FunPay (DE) |
| --- | --- |
| ![Keys für Rubel](screenshots/44-keys-de.png) | ![SynapseXseller](screenshots/45-funpay-de.png) |

| New visual polish | Light-theme details |
| --- | --- |
| ![Visual](screenshots/46-visual.png) | ![Details](screenshots/47-detail-light.png) |

| Empty comparison | Filled comparison |
| --- | --- |
| ![Compare](screenshots/48-compare-light.png) | ![Compare](screenshots/49-compare-filled.png) |

| Color accents | Amber | Ocean |
| --- | --- | --- |
| ![Accents](screenshots/50-accents.png) | ![Amber](screenshots/51-accent-amber.png) | ![Ocean](screenshots/52-accent-ocean.png) |

| Accent-aware navigation |
| --- |
| ![Navigation](screenshots/53-nav-accent.png) |

| Language picker | Russian interface |
| --- | --- |
| ![Language picker](screenshots/54-language-picker.png) | ![Russian interface](screenshots/55-language-ru.png) |

| Default text | Large text |
| --- | --- |
| ![Default text](screenshots/56-text-size-default.png) | ![Large text](screenshots/57-text-size-large.png) |

| Reduce motion | |
| --- | --- |
| ![Reduce motion](screenshots/58-reduce-motion.png) | |

More in [`screenshots/`](screenshots/) and on the [project website](https://gagagogus123-blip.github.io/weao-android/).

## Download

**Latest: 1.10.27** · Android 8.0+ · ~4.03 MB · free

- [**Download WEAO.apk**](https://github.com/gagagogus123-blip/weao-android/releases/latest/download/WEAO.apk)
- [Latest release](https://github.com/gagagogus123-blip/weao-android/releases/latest)
- [Update channel](https://github.com/gagagogus123-blip/weao-android/releases)

SHA-256 of the current APK:

```text
075B995F678B714C0BA2C27A7DC3788C7E83455F60E313BD3BBF5DA1481C5403
```

> The APK is signed with a debug key so sideload updates install over previous versions. This is intentional for direct distribution; a Google Play release would need a separate signing key and AAB.

## Install

1. Download `WEAO.apk`.
2. Open it and allow installation from unknown sources.
3. Install and launch the app.

Via ADB:

```bash
adb install -r WEAO.apk
```

Updates keep app data: package and signature stay the same, `versionCode` increases. On Android 15+ the system installer may require tapping “Open” after an in-app update.

## Why not Google Play?

Google Play prohibits apps that update themselves outside Play, and the app uses a direct GitHub update channel. It also restricts `REQUEST_INSTALL_PACKAGES` to app-installation core use cases. Direct distribution is the intended channel for this project; no Play build is planned.

## Privacy

- No accounts, ads or analytics.
- Favorites, notes, history and settings are stored locally.
- Network access is used for the public WEAO API, logos, GitHub update checks and external links.
- Data is not sold or shared.

See [PRIVACY.md](PRIVACY.md) for details.

## Disclaimer

- This is an **unofficial** project, not affiliated with WEAO, Vienna Softworks, Roblox Corporation or exploit authors.
- All names, logos, data and images belong to their owners.
- The app does not guarantee “undetected” status or safety. Using third-party software and the risk of a Roblox ban are the user's responsibility.
- The app does not sell keys or receive commissions from external links.
- Data may be incomplete or outdated; verify with the original sources.

## Build

Requirements: **JDK 17**, Android SDK **37.2**, Android Studio or CLI.

```bash
git clone https://github.com/gagagogus123-blip/weao-android.git
cd weao-android
./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The release build uses the debug signing config for sideload update continuity; replace `signingConfig` in `app/build.gradle.kts` for your own release.

CI workflow template: [`ci/android.yml`](ci/android.yml). To enable it, add the file under `.github/workflows/` in the GitHub web UI or grant the token `workflow` scope (see [`ci/README.md`](ci/README.md)).

## iOS (beta)

The native SwiftUI port lives in [`ios/`](ios/). This MVP includes the list, details, versions, themes and accents, favorites and English/Russian UI.

Build an unsigned IPA on macOS with XcodeGen:

```bash
brew install xcodegen
bash ios/build.sh
```

GitHub Actions template: [`ci/ios.yml`](ci/ios.yml). Enable it through `.github/workflows/` or run `gh auth refresh -h github.com -s workflow`.

## Contributing

Issues and pull requests are welcome. Please do not add cheats, keys, malware or anti-cheat bypasses. Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a PR.

Questions and community posts: [GitHub Discussions](https://github.com/gagagogus123-blip/weao-android/discussions).

For security issues, use [SECURITY.md](SECURITY.md) instead of a public issue.

## License

Source code is licensed under the [MIT License](LICENSE). Third-party names, logos, data and images are not covered by this license — see [NOTICE](NOTICE).

## Share

- [X / Twitter](https://twitter.com/intent/tweet?text=WEAO%20Companion%20%E2%80%94%20Android%20WEAO%20tracker&url=https%3A%2F%2Fgagagogus123-blip.github.io%2Fweao-android%2F)
- [Telegram](https://t.me/share/url?url=https%3A%2F%2Fgagagogus123-blip.github.io%2Fweao-android%2F&text=WEAO%20Companion%20%E2%80%94%20Android%20WEAO%20tracker)
- [Reddit](https://www.reddit.com/submit?url=https%3A%2F%2Fgagagogus123-blip.github.io%2Fweao-android%2F&title=WEAO%20Companion%20%E2%80%94%20Android%20WEAO%20tracker)

---

<p align="center">
  Built with Kotlin and Jetpack Compose.<br>
  <a href="https://github.com/gagagogus123-blip/weao-android">GitHub</a> ·
  <a href="https://gagagogus123-blip.github.io/weao-android/">Website</a> ·
  <a href="https://github.com/gagagogus123-blip/weao-android/discussions">Discussions</a> ·
  <a href="https://github.com/gagagogus123-blip/weao-android/releases/latest">Download</a>
</p>
