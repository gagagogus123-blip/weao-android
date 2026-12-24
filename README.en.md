<p align="center">
  <img src="docs/assets/banner.png" alt="WEAO Companion — iOS Liquid Glass Android client" width="100%">
</p>

<h1 align="center">WEAO Companion for Android</h1>

<p align="center">
  Native <b>WhatExpsAre.Online</b> tracker client in an <b>iOS Liquid Glass</b> design — Kotlin + Jetpack Compose.<br>
  Exploit statuses, Roblox versions, comparison, script library, pricing, and direct auto-updates.
</p>

<p align="center">
  <a href="https://github.com/gagagogus123-blip/weao-android/releases/latest">
    <img src="https://img.shields.io/github/v/release/gagagogus123-blip/weao-android?style=for-the-badge&color=64A9FF&labelColor=0D1730" alt="Latest release">
  </a>
  <a href="https://github.com/gagagogus123-blip/weao-android/releases">
    <img src="https://img.shields.io/github/downloads/gagagogus123-blip/weao-android/total?style=for-the-badge&color=37D88A&labelColor=0D1730" alt="Downloads">
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/license-MIT-A78BFA?style=for-the-badge&labelColor=0D1730" alt="MIT License">
  </a>
  <a href="https://developer.android.com/about/versions/oreo">
    <img src="https://img.shields.io/badge/Android-8.0%2B-37D88A?style=for-the-badge&logo=android&logoColor=white&labelColor=0D1730" alt="Android 8.0+">
  </a>
</p>

<p align="center">
  <a href="https://github.com/gagagogus123-blip/weao-android/releases/latest/download/WEAO.apk">
    <img src="https://img.shields.io/badge/Download_WEAO.apk_(v1.10.30)-64A9FF?style=for-the-badge&logo=android&logoColor=06132B" alt="Download APK">
  </a>
  &nbsp;
  <a href="https://gagagogus123-blip.github.io/weao-android/">
    <img src="https://img.shields.io/badge/Website-162444?style=for-the-badge&logo=githubpages&logoColor=white" alt="Website">
  </a>
  &nbsp;
  <a href="README.md">
    <img src="https://img.shields.io/badge/Русский-README-223254?style=for-the-badge" alt="Russian README">
  </a>
</p>

> **Unofficial client.** Not affiliated with WEAO, Vienna Softworks, or Roblox. Names, logos, and data belong to their respective owners. This app never injects into Roblox, bypasses anti-cheat, or executes scripts — it is an informational tracker for public data.

---

## What's new in 1.10.30

- **iOS Liquid Glass polish:** white-thumb `WeaoSwitch` toggles, unified `32dp` rounded Liquid Glass bottom sheets with translucent scrims.
- **Cohesive glass controls:** floating glass search bar & badges in Scripts, circular glass top-bar buttons across Compare, Key Markets, FunPay Seller, and Swipe Deck.
- **Liquid motion (1.10.29):** `IosMotion` springs, draggable jelly-stretch tab & segmented lenses with traveling specular sheen, and desynchronized optical glass spheres with soft multi-layer reflections.

## Screenshots (v1.10.30 — iOS Liquid Glass)

| Exploits | Roblox Versions | Scripts |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-exploits.png" alt="Exploits" width="260"> | <img src="screenshots/liquid-versions.png" alt="Roblox Versions" width="260"> | <img src="screenshots/liquid-scripts.png" alt="Scripts" width="260"> |

| Settings & iOS Toggles | Accent Bubbles | What's New |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-more.png" alt="Settings" width="260"> | <img src="screenshots/liquid-accents.png" alt="Accent Bubbles" width="260"> | <img src="screenshots/liquid-whats-new.png" alt="What's New" width="260"> |

More screenshots live in [`screenshots/`](screenshots/) and on the [project website](https://gagagogus123-blip.github.io/weao-android/).

## Features

| Area | Highlights |
| --- | --- |
| **Exploits** | Live statuses across Windows / Mac / Android / iOS Script Executors & Windows Externals, UNC/sUNC scores, detection flags, 0–100 recommendations, and quick filters. |
| **iOS Liquid Glass** | Luminous floating optical spheres, frosted cards, elastic droplet lenses on nav and segmented controls, white-thumb iOS toggles, and spring press physics. |
| **Roblox Versions** | Current, Future, and Past builds for Windows, Mac, Android, and iOS with one-tap deploy-hash copy and RDD download links. |
| **Compare & Swipe** | Side-by-side comparison with leader highlight and random pair picker, plus a swipe deck for quick discovery and favorites. |
| **Scripts & Notes** | Local snippet library (search, copy, share, clipboard paste) and personal per-exploit notes stored only on device. |
| **Personalization** | System, dark, light, and AMOLED themes, 6 luminous accent bubbles, text scaling (92% / 100% / 112%), Reduce Motion, and **8 languages** (EN/RU/ES/PT/DE/FR/TR/UK). |
| **Auto-updates** | Checks the Gist manifest with GitHub Releases fallback, verifies SHA-256, and installs in place preserving all data. |

> Scripts are stored purely as text notes. The app never executes Lua code or interacts with the Roblox client.

## Download & Install

**Latest release: `1.10.30`** (`versionCode = 62`) · Android 8.0+ · `4.03 MB` · free & open source

- [**Download WEAO.apk**](https://github.com/gagagogus123-blip/weao-android/releases/latest/download/WEAO.apk)
- [Release v1.10.30](https://github.com/gagagogus123-blip/weao-android/releases/tag/v1.10.30)
- [All releases](https://github.com/gagagogus123-blip/weao-android/releases)

```text
SHA-256: 3EC7F9FA77D12FC4C1419C683611104B6392E5569AFE91B8D7F38BE591B35B85
```

Install via ADB:

```bash
adb install -r WEAO.apk
```

Updates keep all app data (`package` and signing key remain identical, `versionCode` incremented to `62`). Direct distribution via GitHub Releases is intentional since Google Play forbids self-updating apps outside the store.

## Privacy

- No accounts, ads, or analytics.
- Favorites, scripts, notes, history, and preferences stay strictly local.
- Network access is only used for the public WEAO API, logo assets, and GitHub update checks.

See [PRIVACY.md](PRIVACY.md) for details.

## Build from Source

Requirements: **JDK 17**, Android SDK **37.2**, `ANDROID_HOME`.

```bash
git clone https://github.com/gagagogus123-blip/weao-android.git
cd weao-android
./gradlew testDebugUnitTest :app:assembleRelease
```

Stack: Gradle 9.8.2, AGP 9.5.3, Kotlin 2.3.21, Compose BOM 2026.12.00.

## Contributing & License

Issues and PRs are welcome ([CONTRIBUTING.md](CONTRIBUTING.md), [Discussions](https://github.com/gagagogus123-blip/weao-android/discussions)). Report vulnerabilities via [SECURITY.md](SECURITY.md).

Source code is licensed under the [MIT License](LICENSE). Third-party names, logos, and data are excluded — see [NOTICE](NOTICE).

---

<p align="center">
  Built with Kotlin and Jetpack Compose · <a href="https://gagagogus123-blip.github.io/weao-android/">Website</a> · <a href="https://github.com/gagagogus123-blip/weao-android/releases/latest">Download APK</a> · <a href="https://github.com/gagagogus123-blip/weao-android/discussions">Discussions</a>
</p>
