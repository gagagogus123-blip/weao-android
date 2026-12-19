<p align="center">
  <img src="docs/assets/banner.png" alt="WEAO Companion — неофициальный Android-клиент WEAO" width="100%">
</p>

<h1 align="center">WEAO Companion для Android</h1>

<p align="center">
  Нативный клиент трекера <b>WhatExpsAre.Online</b> на Kotlin + Jetpack Compose.<br>
  Статусы эксплойтов, версии Roblox, сравнение, цены и обновления — в одном приложении.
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
    <img src="https://img.shields.io/badge/Скачать_APK-22C55E?style=for-the-badge&logo=android&logoColor=white" alt="Скачать APK">
  </a>
  &nbsp;
  <a href="https://gagagogus123-blip.github.io/weao-android/">
    <img src="https://img.shields.io/badge/Сайт-0F172A?style=for-the-badge&logo=githubpages&logoColor=white" alt="Сайт">
  </a>
  &nbsp;
  <a href="README.en.md">
    <img src="https://img.shields.io/badge/English-README-6B7280?style=for-the-badge" alt="English README">
  </a>
</p>

> **Неофициальный клиент.** Не связан с WEAO, Vienna Softworks или Roblox. Названия, логотипы и данные принадлежат их владельцам. Приложение не является чит-клиентом или экзекутором: оно не внедряется в Roblox, не обходит античит и не исполняет скрипты. Это информационный трекер публичных данных.

---

## Что это?

**WEAO Companion** — нативное Android-приложение для просмотра публичного трекера **WhatExpsAre.Online** ([weao.gg](https://weao.gg)). Это не WebView-обёртка: интерфейс полностью написан на Kotlin и Jetpack Compose, с офлайн-кэшем, анимациями, темами и **восемью языками интерфейса**.

Приложение показывает статусы эксплойтов, версии Roblox, цены, обнаружение, рекомендации и позволяет сравнивать записи. Оно **не продаёт ключи**, не содержит читов и не выполняет сторонний код — только отображает публичные данные и ссылки на сайты авторов.

## Возможности

- **Статусы и обнаружение.** Обновлён/не обновлён, обнаружен/не обнаружен, UNC и sUNC, причина обнаружения.
- **Рекомендация 0–100.** Оценка внутри категории, лидер раздела и разбор факторов — без гарантий «безопасности».
- **Цены и выгода.** Бесплатные и платные, примерная цена за день, сравнение с лидером.
- **Версии Roblox.** Windows, Mac, Android и iOS: актуальные версии, хеши и ссылки RDD.
- **Сравнение.** Два эксплойта рядом: цена, обновление, обнаружение, ключи, UNC/sUNC и возможности.
- **Свайп-колода.** Быстрый просмотр карточек и добавление в избранное в полном режиме.
- **Избранное, история и заметки.** Всё хранится локально на устройстве.
- **8 языков.** Английский, русский, испанский, португальский, немецкий, французский, турецкий и украинский. Полностью переведены экраны, история What’s New, FunPay и ключи за рубли. В разделе «Ещё» можно выбрать системный язык или любой из восьми независимо от Android; выбор сохраняется. Если перевода нет — English.
- **Размер текста.** Компактный 92%, стандартный 100% и крупный 112%. Масштаб применяется сразу ко всему интерфейсу без изменения сетки и отступов; выбор сохраняется.
- **Уменьшить анимации.** Отдельный переключатель отключает фоновое свечение, пульсы, плавающие эффекты и плавные переходы. Интерфейс становится спокойнее; выбор сохраняется.
- **Живой интерфейс.** Анимированные полосы рекомендаций, мягкое свечение карточек, пульс LIVE, фокус поиска, парящая шапка и пружинистые иконки вкладок.
- **Ярлыки приложения.** Долгое нажатие на иконку открывает «Эксплойты», «Версии», «Сравнение» и «Свайп-колоду».
- **Плавная смена темы.** Переход между тёмной, светлой и AMOLED-темой анимируется.
- **Сравнение.** VS-бейдж, случайная пара и пружинистый отклик при выборе двух эксплойтов.
- **6 цветовых акцентов.** Изумруд, океан, лаванда, янтарь, роза и бирюза. Акцент применяется к карточкам, кнопкам, чипам и навигации, отдельно для тёмной, светлой и AMOLED-темы. Выбор сохраняется.
- **Темы и режимы.** Системная, тёмная, светлая и AMOLED; простой и полный интерфейс.
- **Автообновление.** Приложение проверяет GitHub Releases и аккуратно обновляется поверх старой версии.
- **Без WebView.** Нативный Compose-интерфейс, плавные переходы и эффекты нижней панели.

> Скрипты в приложении — это текстовые заметки с копированием в буфер обмена. Приложение не запускает их и не внедряет в Roblox.

## Скриншоты

| Эксплойты | Детали | Фильтры |
| --- | --- | --- |
| ![Эксплойты](screenshots/01-exploits.png) | ![Детали](screenshots/03-detail.png) | ![Фильтры](screenshots/05-filters.png) |

| Версии Roblox | Сравнение | Экран загрузки |
| --- | --- | --- |
| ![Версии](screenshots/06-versions.png) | ![Сравнение](screenshots/28-compare.png) | ![Загрузка](screenshots/25-launch.png) |

| Светлая тема | Что нового | Полный режим |
| --- | --- | --- |
| ![Светлая тема](screenshots/07-light.png) | ![Что нового](screenshots/11-whats-new.png) | ![Полный режим](screenshots/41-full-mode.png) |

| Языки интерфейса | Türkçe |
| --- | --- |
| ![Español](screenshots/42-languages.png) | ![Türkçe](screenshots/43-turkce.png) |

| Ключи за рубли (DE) | FunPay (DE) |
| --- | --- |
| ![Keys für Rubel](screenshots/44-keys-de.png) | ![SynapseXseller](screenshots/45-funpay-de.png) |

| Новый визуал | Детали в светлой теме |
| --- | --- |
| ![Визуал](screenshots/46-visual.png) | ![Детали](screenshots/47-detail-light.png) |

| Сравнение без выбора | Сравнение заполнено |
| --- | --- |
| ![Сравнение](screenshots/48-compare-light.png) | ![Сравнение](screenshots/49-compare-filled.png) |

| Цветовые акценты | Янтарь | Океан |
| --- | --- | --- |
| ![Акценты](screenshots/50-accents.png) | ![Янтарь](screenshots/51-accent-amber.png) | ![Океан](screenshots/52-accent-ocean.png) |

| Навигация с акцентом |
| --- |
| ![Навигация](screenshots/53-nav-accent.png) |

| Выбор языка | Русский интерфейс |
| --- | --- |
| ![Выбор языка](screenshots/54-language-picker.png) | ![Русский интерфейс](screenshots/55-language-ru.png) |

| Стандартный текст | Крупный текст |
| --- | --- |
| ![Стандартный текст](screenshots/56-text-size-default.png) | ![Крупный текст](screenshots/57-text-size-large.png) |

| Уменьшить анимации | |
| --- | --- |
| ![Уменьшить анимации](screenshots/58-reduce-motion.png) | |

Больше скриншотов — в папке [`screenshots/`](screenshots/) и на [сайте проекта](https://gagagogus123-blip.github.io/weao-android/).

## Скачать

**Последняя версия: 1.10.28** · Android 8.0+ · ~4,03 МБ · бесплатно

- [**Скачать WEAO.apk**](https://github.com/gagagogus123-blip/weao-android/releases/latest/download/WEAO.apk)
- [Страница релиза](https://github.com/gagagogus123-blip/weao-android/releases/latest)
- [Канал обновлений](https://github.com/gagagogus123-blip/weao-android/releases)

<p align="center">
  <img src="docs/assets/qr.png" alt="QR-код на сайт WEAO Companion" width="150">
  <br>
  <sub>QR-код ведёт на сайт с кнопкой скачивания</sub>
</p>

Контрольная сумма текущего APK:

```text
SHA-256: 488EA3A88E9D01BBEF669CC5F388ACCA57A06B8F823E7C5D0A0B0A63A2D8A6C6
```

> APK подписан debug-ключом, чтобы обновления поверх предыдущих версий устанавливались без удаления. Это нормально для сайдлоада; для Google Play нужна отдельная подпись и сборка AAB.

## Установка

1. Скачайте `WEAO.apk` по ссылке выше.
2. Откройте файл и разрешите установку из неизвестных источников для браузера или файлового менеджера.
3. Установите приложение и откройте его.

Через ADB:

```bash
adb install -r WEAO.apk
```

Обновление поверх любой предыдущей версии сохраняет данные: package и подпись совпадают, `versionCode` увеличивается. На Android 15+ после встроенного обновления может потребоваться вручную нажать «Открыть» в системном установщике.

## Обновления

При включённом автообновлении приложение сначала проверяет [манифест в Gist](https://gist.githubusercontent.com/gagagogus123-blip/87190254a75d3ec3f49621f3b73f5ca1/raw/gist-update.json). Если он недоступен, приложение обращается к [GitHub Releases](https://github.com/gagagogus123-blip/weao-android/releases/latest/download/update.json). После успешной проверки следующая автоматическая проверка возможна через шесть часов. Вручную проверить обновления можно в любой момент.

Автообновление работает только в сайдлоад-сборке. В Google Play такая схема запрещена, поэтому Play-версия не публикуется. Это осознанный выбор: приложение распространяется напрямую.

## Приватность

- Нет аккаунтов, рекламы и аналитики.
- Избранное, заметки, история и настройки хранятся только на устройстве.
- Сеть используется для публичного API WEAO, загрузки логотипов, проверки обновлений GitHub и открытия внешних ссылок.
- Данные не продаются и не передаются третьим лицам.

Подробнее — в [PRIVACY.md](PRIVACY.md).

## Дисклеймер

- Проект **неофициальный** и не связан с WEAO, Vienna Softworks, Roblox Corporation или авторами эксплойтов.
- Все названия, логотипы, данные и изображения принадлежат их владельцам.
- Приложение не гарантирует «undetected» или безопасность использования эксплойтов. Решение об использовании стороннего ПО и риск блокировки аккаунта Roblox пользователь принимает сам.
- Приложение не продаёт ключи и не получает комиссию за переходы по внешним ссылкам.
- Данные могут быть неполными или устаревшими; проверяйте первоисточники.

## Сборка

Требования: **JDK 17**, Android SDK **37.2**, Android Studio или командная строка.

```bash
git clone https://github.com/gagagogus123-blip/weao-android.git
cd weao-android
./gradlew :app:assembleDebug
```

APK появится в `app/build/outputs/apk/debug/app-debug.apk`. Release-сборка использует debug-подпись для совместимости с сайдлоад-обновлениями; для собственного релиза замените `signingConfig` в `app/build.gradle.kts`.

CI собирает debug APK на каждый push и pull request: шаблон workflow лежит в [`ci/android.yml`](ci/android.yml). Чтобы включить его, добавьте файл в `.github/workflows/` через веб-интерфейс GitHub или выдайте токену scope `workflow` (см. [`ci/README.md`](ci/README.md)).

## Структура

```text
app/src/main/java/gg/weao/companion/
├── data/            API, модели, фильтры, рекомендации, обновления
├── ui/
│   ├── components/  общие компоненты, фон, загрузка, фильтры
│   ├── screens/     экраны приложения
│   └── theme/       цвета, типографика, темы
└── util/            даты, ссылки, буфер обмена

docs/                сайт GitHub Pages
screenshots/         скриншоты для README
press/               пресс-кит и баннеры
promo/               готовые тексты для площадок
dist/                манифесты обновлений
```

## iOS (beta)

Нативный SwiftUI-порт находится в [`ios/`](ios/). Это MVP: список, детали, версии, темы и акценты, избранное, английский и русский интерфейс.

Unsigned IPA собирается на macOS с XcodeGen:

```bash
brew install xcodegen
bash ios/build.sh
```

Шаблон GitHub Actions — [`ci/ios.yml`](ci/ios.yml). Включите его через `.github/workflows/` или выполните `gh auth refresh -h github.com -s workflow`.

## Участие

Issues и pull request'ы приветствуются. Пожалуйста, не добавляйте в проект читы, ключи, вредоносный код и способы обхода античита. Перед PR прочитайте [CONTRIBUTING.md](CONTRIBUTING.md).

Обсуждения, вопросы и показ своих настроек — в [GitHub Discussions](https://github.com/gagagogus123-blip/weao-android/discussions).

Для уязвимостей используйте [SECURITY.md](SECURITY.md), а не публичный issue.

## Лицензия

Код распространяется по [MIT License](LICENSE). Сторонние названия, логотипы, данные и изображения не покрываются этой лицензией — см. [NOTICE](NOTICE).

## Поделиться проектом

- [X / Twitter](https://twitter.com/intent/tweet?text=WEAO%20Companion%20%E2%80%94%20Android-%D0%BA%D0%BB%D0%B8%D0%B5%D0%BD%D1%82%20%D1%82%D1%80%D0%B5%D0%BA%D0%B5%D1%80%D0%B0%20%D1%8D%D0%BA%D1%81%D0%BF%D0%BB%D0%BE%D0%B9%D1%82%D0%BE%D0%B2&url=https%3A%2F%2Fgagagogus123-blip.github.io%2Fweao-android%2F)
- [Telegram](https://t.me/share/url?url=https%3A%2F%2Fgagagogus123-blip.github.io%2Fweao-android%2F&text=WEAO%20Companion%20%E2%80%94%20Android-%D0%BA%D0%BB%D0%B8%D0%B5%D0%BD%D1%82%20%D1%82%D1%80%D0%B5%D0%BA%D0%B5%D1%80%D0%B0%20%D1%8D%D0%BA%D1%81%D0%BF%D0%BB%D0%BE%D0%B9%D1%82%D0%BE%D0%B2)
- [ВКонтакте](https://vk.com/share.php?url=https%3A%2F%2Fgagagogus123-blip.github.io%2Fweao-android%2F&title=WEAO%20Companion%20%E2%80%94%20Android-%D0%BA%D0%BB%D0%B8%D0%B5%D0%BD%D1%82%20%D1%82%D1%80%D0%B5%D0%BA%D0%B5%D1%80%D0%B0)
- [Reddit](https://www.reddit.com/submit?url=https%3A%2F%2Fgagagogus123-blip.github.io%2Fweao-android%2F&title=WEAO%20Companion%20%E2%80%94%20Android%20WEAO%20tracker)

---

<p align="center">
  Сделано на Kotlin и Jetpack Compose.<br>
  <a href="https://github.com/gagagogus123-blip/weao-android">GitHub</a> ·
  <a href="https://gagagogus123-blip.github.io/weao-android/">Сайт</a> ·
  <a href="https://github.com/gagagogus123-blip/weao-android/discussions">Discussions</a> ·
  <a href="https://github.com/gagagogus123-blip/weao-android/releases/latest">Скачать</a>
</p>
