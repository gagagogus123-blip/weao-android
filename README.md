<p align="center">
  <img src="docs/assets/banner.png" alt="WEAO Companion — Поиск скриптов и светлые темы" width="100%">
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
    <img src="https://img.shields.io/badge/Скачать_WEAO.apk_(v1.10.33)-64A9FF?style=for-the-badge&logo=android&logoColor=06132B" alt="Скачать APK">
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

## Что нового в 1.10.33

- Исправлены 5 случаев сбоя кодировки разделителя (`В·` → `·`) в `ExploitDetailScreen`, выровнена иконка избранного и переработаны кнопки `Buy` и «Ключи за рубли».
- Исправлены строчные названия месяцев в «Версиях» (`December 15`, `October 22`).
- Убрана непрозрачная нижняя плашка и выровнены переключатели в `FilterSheet`; добавлен единый стеклянный стиль в `KeyMarketsScreen`, `VersionsScreen` и `SwipeDeckScreen` с высоким контрастом в светлых темах; закреплена панель `Отмена / Сохранить` в редакторе скриптов; заменена иконка внешней ссылки у «Проверить обновления».

## Что нового в 1.10.32

- **Поиск скриптов на игры (ScriptBlox):** новая страница с фильтрами (работают/патч, без ключа/с ключом, проверенные, бесплатные/платные, универсальные/для игры, только хабы, в тренде), чипами популярных игр, сортировкой (`Просмотры`, `Лайки`, `Новые`, `Обновлённые`), пагинацией, предпросмотром Lua и сохранением в библиотеку.
- **Переработанные светлые темы (`Crystal Day` и `Sakura Mist`):** спокойный небесно-сланцевый и пыльно-розовый фон без бликов, чёткие белые карточки с видимыми тонированными рамками, высокий контраст текста и контрастная нижняя панель.

## Скриншоты (v1.10.32 — Поиск скриптов & Светлые темы)

| Поиск скриптов (Crystal) | Фильтры каталога | Хрустальный день |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-catalog.png" alt="Поиск скриптов" width="260"> | <img src="screenshots/liquid-catalog-filters.png" alt="Фильтры" width="260"> | <img src="screenshots/liquid-crystal.png" alt="Crystal Day" width="260"> |

| Туман сакуры | Поиск (Sakura) | Предпросмотр кода |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-sakura.png" alt="Sakura Mist" width="260"> | <img src="screenshots/liquid-catalog-sakura.png" alt="Поиск Sakura" width="260"> | <img src="screenshots/liquid-catalog-preview.png" alt="Предпросмотр" width="260"> |

| Галерея тем | Скрипты 2.0 | Северное сияние |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-themes.png" alt="Галерея тем" width="260"> | <img src="screenshots/liquid-scripts.png" alt="Скрипты 2.0" width="260"> | <img src="screenshots/liquid-aurora.png" alt="Aurora Borealis" width="260"> |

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

**Последняя версия: `1.10.33`** (`versionCode = 65`) · Android 8.0+ · `4,19 МБ` · бесплатно

- [**Скачать WEAO.apk**](https://github.com/gagagogus123-blip/weao-android/releases/latest/download/WEAO.apk)
- [Страница релиза v1.10.33](https://github.com/gagagogus123-blip/weao-android/releases/tag/v1.10.33)
- [Все релизы](https://github.com/gagagogus123-blip/weao-android/releases)

<p align="center">
  <img src="docs/assets/qr.png" alt="QR-код на сайт WEAO Companion" width="144"><br>
  <sub>QR-код ведёт на сайт с кнопкой скачивания</sub>
</p>

```text
SHA-256: 71B591A5F942E4E25BDF535EB81A57219282BE12A97256A493776027F8D51EBB
```

Установка через ADB:

```bash
adb install -r WEAO.apk
```

Обновление поверх любой предыдущей версии сохраняет все данные (`package` и подпись совпадают, `versionCode` увеличен до `65`). APK подписан debug-ключом намеренно — для непрерывности сайдлоад-обновлений; Google Play не используется из-за политики в отношении самообновления вне магазина.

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
