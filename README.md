<p align="center">
  <img src="docs/assets/banner.png" alt="WEAO Companion — 9 тем и Скрипты 2.0" width="100%">
</p>

<h1 align="center">WEAO Companion для Android</h1>

<p align="center">
  Нативный клиент трекера <b>WhatExpsAre.Online</b> в стиле <b>iOS Liquid Glass</b> на Kotlin + Jetpack Compose.<br>
  9 именованных тем с уникальными живыми фонами, «Скрипты 2.0» с подсветкой Lua, версии Roblox, сравнение и автообновления.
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
    <img src="https://img.shields.io/badge/Скачать_WEAO.apk_(v1.10.31)-64A9FF?style=for-the-badge&logo=android&logoColor=06132B" alt="Скачать APK">
  </a>
  &nbsp;
  <a href="https://gagagogus123-blip.github.io/weao-android/">
    <img src="https://img.shields.io/badge/Открыть_сайт-162444?style=for-the-badge&logo=githubpages&logoColor=white" alt="Сайт">
  </a>
  &nbsp;
  <a href="README.en.md">
    <img src="https://img.shields.io/badge/English-README-223254?style=for-the-badge" alt="English README">
  </a>
</p>

> **Неофициальный клиент.** Не связан с WEAO, Vienna Softworks или Roblox. Названия, логотипы и данные принадлежат их владельцам. Приложение не внедряется в Roblox, не обходит античит и не исполняет скрипты — это информационный трекер публичных данных.

---

## Что нового в 1.10.31

- **9 именованных тем с уникальными живыми фонами:** убран отдельный выбор цвета акцента. Вместо него — галерея тем (`Midnight Glass`, `Crystal Day`, `Obsidian OLED`, `Aurora Borealis`, `Sunset Amber`, `Sakura Mist`, `Lavender Dusk`, `Cyber Mint`, `Crimson Velvet` + `System`), доступная в простом и полном режиме. Каждая тема перекрашивает фон, стекло, кромки, навигацию, кнопки, тумблеры, экран запуска и подсветку Lua.
- **Вкладка «Скрипты» 2.0:** локальная Lua-библиотека с адаптивной подсветкой синтаксиса, номерами строк, категориями, тегами, закреплением, сортировкой (`Недавние`, `Частые`, `A–Z`), счётчиком копирований, просмотрщиком (перенос строк, размер шрифта), редактором (`Код / Просмотр`, защита от потери правок), **8 безопасными Luau-шаблонами** и JSON-бэкапом/импортом.
- **Полировка и исправления:** контрастный текст во всех `ModalBottomSheet`, стеклянные пилюли для FAB и уведомлений без двойных рамок, обновлённый интерактивный сайт GitHub Pages с живой примеркой всех 9 тем.

## Скриншоты (v1.10.31 — Темы & Скрипты 2.0)

| Галерея тем | Скрипты 2.0 | Шаблоны Luau |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-themes.png" alt="Галерея тем" width="260"> | <img src="screenshots/liquid-scripts.png" alt="Скрипты 2.0" width="260"> | <img src="screenshots/liquid-templates.png" alt="Шаблоны Luau" width="260"> |

| Просмотрщик кода | Северное сияние | Туман сакуры |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-viewer.png" alt="Просмотрщик кода" width="260"> | <img src="screenshots/liquid-aurora.png" alt="Aurora Borealis" width="260"> | <img src="screenshots/liquid-sakura.png" alt="Sakura Mist" width="260"> |

| Янтарный закат | Обсидиан OLED | Эксплойты (Midnight) |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-sunset.png" alt="Sunset Amber" width="260"> | <img src="screenshots/liquid-obsidian.png" alt="Obsidian OLED" width="260"> | <img src="screenshots/liquid-exploits.png" alt="Эксплойты" width="260"> |

Больше кадров — в папке [`screenshots/`](screenshots/) и на [сайте проекта](https://gagagogus123-blip.github.io/weao-android/).

## Возможности

| Раздел | Что внутри |
| --- | --- |
| **9 тем и живых фонов** | `Midnight Glass`, `Crystal Day`, `Obsidian OLED`, `Aurora Borealis`, `Sunset Amber`, `Sakura Mist`, `Lavender Dusk`, `Cyber Mint`, `Crimson Velvet` + `System` — каждая со своей анимацией и полной палитрой. |
| **Скрипты 2.0** | Подсветка синтаксиса Lua/Luau с номерами строк, категории, теги, закрепление, сортировка, просмотрщик с масштабом шрифта, редактор с предпросмотром, 8 шаблонов и JSON-бэкап/импорт. |
| **Эксплойты** | Живые статусы по секциям (Windows / Mac / Android / iOS Script Executor и Windows External), UNC/sUNC, причина обнаружения, рекомендации 0–100 и быстрые фильтры. |
| **iOS Liquid Glass** | Матовые карточки, эластичная линза навигации и переключателей, белые тумблеры iOS, пружинная физика касаний и единые шторки `32dp`. |
| **Версии Roblox** | Current, Future и Past для Windows, Mac, Android и iOS — копирование deploy-хеша в один тап и ссылки на RDD. |
| **Сравнение и свайпы** | Два эксплойта рядом с подсветкой лидера и случайной парой, плюс свайп-колода для быстрого добавления в избранное. |
| **Языки и доступность** | **8 языков** (EN/RU/ES/PT/DE/FR/TR/UK), масштаб текста (92% / 100% / 112%) и «Уменьшить анимации». |
| **Автообновление** | Проверка через Gist-манифест с fallback на GitHub Releases, валидация SHA-256 и установка поверх без потери данных. |

> Скрипты в приложении — это текстовые заметки. Приложение не запускает Lua-код и не взаимодействует с клиентом Roblox.

## Скачать и установить

**Последняя версия: `1.10.31`** (`versionCode = 63`) · Android 8.0+ · `4,12 МБ` · бесплатно

- [**Скачать WEAO.apk**](https://github.com/gagagogus123-blip/weao-android/releases/latest/download/WEAO.apk)
- [Страница релиза v1.10.31](https://github.com/gagagogus123-blip/weao-android/releases/tag/v1.10.31)
- [Все релизы](https://github.com/gagagogus123-blip/weao-android/releases)

<p align="center">
  <img src="docs/assets/qr.png" alt="QR-код на сайт WEAO Companion" width="144"><br>
  <sub>QR-код ведёт на сайт с кнопкой скачивания</sub>
</p>

```text
SHA-256: E33AC29202552576CA4A41A7032201A67D57B0210C2D5DB02F3F16DB145E547E
```

Установка через ADB:

```bash
adb install -r WEAO.apk
```

Обновление поверх любой предыдущей версии сохраняет все данные (`package` и подпись совпадают, `versionCode` увеличен до `63`). APK подписан debug-ключом намеренно — для непрерывности сайдлоад-обновлений; Google Play не используется из-за политики в отношении самообновления вне магазина.

## Приватность

- Нет аккаунтов, рекламы и аналитики.
- Избранное, скрипты, заметки, история и настройки хранятся только локально.
- Сеть используется исключительно для публичного API WEAO, загрузки логотипов и проверки обновлений.

Подробнее — в [PRIVACY.md](PRIVACY.md).

## Сборка из исходников

Требования: **JDK 17**, Android SDK **37.2**, `ANDROID_HOME`.

```bash
git clone https://github.com/gagagogus123-blip/weao-android.git
cd weao-android
./gradlew testDebugUnitTest :app:assembleRelease
```

Проект использует Gradle 9.8.2, AGP 9.5.3, Kotlin 2.3.21 и Compose BOM 2026.12.00.

## Структура проекта

```text
app/src/main/java/gg/weao/companion/
├── data/            API, модели, кэш, фильтры, рекомендации, скрипты и шаблоны, обновления
├── update/          PackageInstaller, статус установки, перезапуск
├── ui/
│   ├── components/  glass(), 9 живых фонов, LuaSyntax, WeaoSwitch, карточки, шторки
│   ├── screens/     Exploits, Detail, Versions, Scripts, Compare, Swipe, Markets, More
│   └── theme/       IosMotion, ThemeSpec (9 тем + System), типографика
└── util/            даты, ссылки, буфер обмена, вибрация

docs/                интерактивный сайт GitHub Pages (9 живых тем, Lua-превью, RU/EN)
screenshots/         актуальные и архивные скриншоты
dist/                манифесты обновлений (update.json, gist-update.json, SHA256SUMS.txt)
ios/                 ранний нативный SwiftUI-порт (beta)
```

## Участие и лицензия

Issues и PR приветствуются ([CONTRIBUTING.md](CONTRIBUTING.md), [GitHub Discussions](https://github.com/gagagogus123-blip/weao-android/discussions)). По вопросам безопасности используйте [SECURITY.md](SECURITY.md).

Код распространяется под [MIT License](LICENSE). Сторонние названия, логотипы и данные — см. [NOTICE](NOTICE).

---

<p align="center">
  Сделано на Kotlin и Jetpack Compose · <a href="https://gagagogus123-blip.github.io/weao-android/">Сайт</a> · <a href="https://github.com/gagagogus123-blip/weao-android/releases/latest">Скачать APK</a> · <a href="https://github.com/gagagogus123-blip/weao-android/discussions">Discussions</a>
</p>
