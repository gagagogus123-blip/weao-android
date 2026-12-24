<p align="center">
  <img src="docs/assets/banner.png" alt="WEAO Companion — iOS Liquid Glass Android client" width="100%">
</p>

<h1 align="center">WEAO Companion для Android</h1>

<p align="center">
  Нативный клиент трекера <b>WhatExpsAre.Online</b> в стиле <b>iOS Liquid Glass</b> на Kotlin + Jetpack Compose.<br>
  Статусы эксплойтов, версии Roblox, сравнение, библиотека скриптов, цены и автообновления.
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
    <img src="https://img.shields.io/badge/Скачать_WEAO.apk_(v1.10.30)-64A9FF?style=for-the-badge&logo=android&logoColor=06132B" alt="Скачать APK">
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

## Что нового в 1.10.30

- **Полировка iOS Liquid Glass:** переключатели `WeaoSwitch` с белым бегунком в стиле iOS, единые скруглённые шторки Liquid Glass (`32dp`) с полупрозрачным scrim.
- **Стеклянный интерфейс на всех экранах:** плавающий стеклянный поиск и бэджи в «Скриптах», круглые стеклянные кнопки в шапках «Сравнения», «Ключей за рубли», «FunPay» и «Свайп-колоды».
- **Жидкие анимации (1.10.29):** пружины `IosMotion`, эластичная перетаскиваемая линза нижней панели и `VersionTabs` с бегущим бликом, независимые оптические сферы с многослойным мягким затуханием бликов.

## Скриншоты (v1.10.30 — iOS Liquid Glass)

| Эксплойты | Версии Roblox | Скрипты |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-exploits.png" alt="Эксплойты" width="260"> | <img src="screenshots/liquid-versions.png" alt="Версии Roblox" width="260"> | <img src="screenshots/liquid-scripts.png" alt="Скрипты" width="260"> |

| Настройки и переключатели iOS | Акцентные пузыри | «Что нового» |
| :---: | :---: | :---: |
| <img src="screenshots/liquid-more.png" alt="Настройки" width="260"> | <img src="screenshots/liquid-accents.png" alt="Акцентные пузыри" width="260"> | <img src="screenshots/liquid-whats-new.png" alt="Что нового" width="260"> |

Больше кадров — в папке [`screenshots/`](screenshots/) и на [сайте проекта](https://gagagogus123-blip.github.io/weao-android/).

## Возможности

| Раздел | Что внутри |
| --- | --- |
| **Эксплойты** | Живые статусы по секциям (Windows / Mac / Android / iOS Script Executor и Windows External), UNC/sUNC, причина обнаружения, рекомендации 0–100 и быстрые фильтры. |
| **iOS Liquid Glass** | Объёмные плавающие сферы с Fresnel-бликом, матовые карточки, эластичная линза навигации и переключателей, белые тумблеры iOS, пружинная физика касаний. |
| **Версии Roblox** | Current, Future и Past для Windows, Mac, Android и iOS — копирование deploy-хеша в один тап и ссылки на RDD. |
| **Сравнение и свайпы** | Два эксплойта рядом с подсветкой лидера и случайной парой, плюс свайп-колода для быстрого добавления в избранное. |
| **Скрипты и заметки** | Локальная библиотека текстовых сниппетов (поиск, копирование, шаринг, вставка из буфера) и личные заметки к эксплойтам. |
| **Персонализация** | Системная, тёмная, светлая и AMOLED-темы, 6 объёмных акцентов, масштаб текста (92% / 100% / 112%), «Уменьшить анимации» и **8 языков** (EN/RU/ES/PT/DE/FR/TR/UK). |
| **Автообновление** | Проверка через Gist-манифест с fallback на GitHub Releases, валидация SHA-256 и установка поверх без потери данных. |

> Скрипты в приложении — это текстовые заметки. Приложение не запускает Lua-код и не взаимодействует с клиентом Roblox.

## Скачать и установить

**Последняя версия: `1.10.30`** (`versionCode = 62`) · Android 8.0+ · `4,03 МБ` · бесплатно

- [**Скачать WEAO.apk**](https://github.com/gagagogus123-blip/weao-android/releases/latest/download/WEAO.apk)
- [Страница релиза v1.10.30](https://github.com/gagagogus123-blip/weao-android/releases/tag/v1.10.30)
- [Все релизы](https://github.com/gagagogus123-blip/weao-android/releases)

<p align="center">
  <img src="docs/assets/qr.png" alt="QR-код на сайт WEAO Companion" width="144"><br>
  <sub>QR-код ведёт на сайт с кнопкой скачивания</sub>
</p>

```text
SHA-256: 3EC7F9FA77D12FC4C1419C683611104B6392E5569AFE91B8D7F38BE591B35B85
```

Установка через ADB:

```bash
adb install -r WEAO.apk
```

Обновление поверх любой предыдущей версии сохраняет все данные (`package` и подпись совпадают, `versionCode` увеличен до `62`). APK подписан debug-ключом намеренно — для непрерывности сайдлоад-обновлений; Google Play не используется из-за политики в отношении самообновления вне магазина.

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
├── data/            API, модели, кэш, фильтры, рекомендации, обновления
├── update/          PackageInstaller, статус установки, перезапуск
├── ui/
│   ├── components/  glass(), плавающие сферы, WeaoSwitch, карточки, шторки
│   ├── screens/     Exploits, Detail, Versions, Scripts, Compare, Swipe, Markets, More
│   └── theme/       IosMotion, темы, акценты, типографика
└── util/            даты, ссылки, буфер обмена, вибрация

docs/                сайт GitHub Pages (iOS Liquid Glass, RU/EN)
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
