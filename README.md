# Playlist Maker

Учебное Android-приложение для поиска треков: главный экран, поиск, настройки.
Написано на Kotlin и Jetpack Compose.

## Требования

- Android Studio Ladybug (2024.2.1) или новее
- JDK 17
- Android SDK Platform 35
- `minSdk` 26, `targetSdk` 35

## Запуск

1. Откройте папку проекта в Android Studio и дождитесь синхронизации Gradle.
2. Выберите эмулятор или устройство с Android 8.0 и новее.
3. Нажмите **Run**.

Из терминала: `./gradlew assembleDebug` — сборка, `./gradlew testDebugUnitTest` — тесты.

## Архитектура

- `data` — `Storage` (эмулятор сервера), `NetworkClient`, реализация репозитория
- `domain` — модель `Track` и интерфейс `TracksRepository`
- `ui` — экраны, `SearchViewModel`, навигация (`PlaylistHost`)

UI обращается к данным только через интерфейс из `domain`. Зависимости создаёт Koin.
