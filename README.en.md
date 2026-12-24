<p align="center">
  <img src="docs/assets/banner.png" alt="WEAO Companion — 9 Themes & Scripts 2.0" width="100%">
</p>

<h1 align="center">WEAO Companion for Android</h1>

<p align="center">
  Native <b>WhatExpsAre.Online</b> tracker client in an <b>iOS Liquid Glass</b> design — Kotlin + Jetpack Compose.<br>
  9 named full-palette themes with unique live wallpapers, Scripts 2.0 with Lua highlighting, Roblox versions, compare, and auto-updates.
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
    <img src="https://img.shields.io/badge/Download_WEAO.apk_(v1.10.31)-64A9FF?style=for-the-badge&logo=android&logoColor=06132B" alt="Download APK">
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

## What's new in 1.10.31

- **9 named full-palette themes with unique live wallpapers:** replaced the separate accent color picker with a full-app theme gallery (`Midnight Glass`, `Crystal Day`, `Obsidian OLED`, `Aurora Borealis`, `Sunset Amber`, `Sakura Mist`, `Lavender Dusk`, `Cyber Mint`, `Crimson Velvet` + `System`) available in both simple and full modes. Every theme recolors wallpapers, glass surfaces, rims, navigation, buttons, toggles, launch screen, and Lua syntax highlighting.
- **Scripts 2.0:** local offline Lua snippet library with theme-adaptive syntax highlighting, line numbers, categories, tags, pinning, sorting (`Recent`, `Most used`, `A–Z`), copy counters, fullscreen viewer (line wrap, font sizing), editor with live `Edit / Preview` pill and discard guard, **8 educational Luau templates**, and JSON backup/import.
- **Polish & fixes:** crisp `onSurface` contrast across every `ModalBottomSheet`, custom glass FAB and Snackbar pills without double borders, and a revamped interactive GitHub Pages website with live theme switching.

## Screenshots (v1.10.31 — Themes & Scripts 2.0)

| Theme Gallery | Scripts 2.0 | Luau Templates |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-themes.png" alt="Theme Gallery" width="260"> | <img src="screenshots/liquid-scripts.png" alt="Scripts 2.0" width="260"> | <img src="screenshots/liquid-templates.png" alt="Luau Templates" width="260"> |

| Code Viewer | Aurora Borealis | Sakura Mist |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-viewer.png" alt="Code Viewer" width="260"> | <img src="screenshots/liquid-aurora.png" alt="Aurora Borealis" width="260"> | <img src="screenshots/liquid-sakura.png" alt="Sakura Mist" width="260"> |

| Sunset Amber | Obsidian OLED | Exploits (Midnight) |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-sunset.png" alt="Sunset Amber" width="260"> | <img src="screenshots/liquid-obsidian.png" alt="Obsidian OLED" width="260"> | <img src="screenshots/liquid-exploits.png" alt="Exploits" width="260"> |

More screenshots live in [`screenshots/`](screenshots/) and on the [project website](https://gagagogus123-blip.github.io/weao-android/).

## Features

| Area | Highlights |
| --- | --- |
| **9 Themes & Wallpapers** | `Midnight Glass`, `Crystal Day`, `Obsidian OLED`, `Aurora Borealis`, `Sunset Amber`, `Sakura Mist`, `Lavender Dusk`, `Cyber Mint`, `Crimson Velvet` + `System` — each with its own animated backdrop and full color system. |
| **Scripts 2.0** | Lua/Luau syntax highlighting with line numbers, categories, tags, pinning, sorting, code viewer with font sizing, live-preview editor, 8 safe starter templates, and clipboard JSON backup/restore. |
| **Exploits** | Live statuses across Windows / Mac / Android / iOS Script Executors & Windows Externals, UNC/sUNC scores, detection flags, 0–100 recommendations, and quick filters. |
| **iOS Liquid Glass** | Frosted cards, elastic droplet lenses on nav and segmented controls, white-thumb iOS toggles, unified `32dp` bottom sheets, and spring press physics. |
| **Roblox Versions** | Current, Future, and Past builds for Windows, Mac, Android, and iOS with one-tap deploy-hash copy and RDD download links. |
| **Compare & Swipe** | Side-by-side comparison with leader highlight and random pair picker, plus a swipe deck for quick discovery and favorites. |
| **Languages & Access** | **8 languages** (EN/RU/ES/PT/DE/FR/TR/UK), text scaling (92% / 100% / 112%), and Reduce Motion. |
| **Auto-updates** | Checks the Gist manifest with GitHub Releases fallback, verifies SHA-256, and installs in place preserving all data. |

> Scripts are stored purely as text notes. The app never executes Lua code or interacts with the Roblox client.

## Download & Install

**Latest release: `1.10.31`** (`versionCode = 63`) · Android 8.0+ · `4.12 MB` · free & open source

- [**Download WEAO.apk**](https://github.com/gagagogus123-blip/weao-android/releases/latest/download/WEAO.apk)
- [Release v1.10.31](https://github.com/gagagogus123-blip/weao-android/releases/tag/v1.10.31)
- [All releases](https://github.com/gagagogus123-blip/weao-android/releases)

```text
SHA-256: E33AC29202552576CA4A41A7032201A67D57B0210C2D5DB02F3F16DB145E547E
```

Install via ADB:

```bash
adb install -r WEAO.apk
```

Updates keep all app data (`package` and signing key remain identical, `versionCode` incremented to `63`). Direct distribution via GitHub Releases is intentional since Google Play forbids self-updating apps outside the store.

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
