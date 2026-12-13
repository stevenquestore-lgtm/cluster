# Bloodchaos cluster ban

Готовый проект под **Android Studio** (Kotlin + Jetpack Compose + локальный DNS VPN-фильтр).

## Что внутри
- Название приложения: **Bloodchaos cluster ban**
- Люкс новогоднее оформление: глубокий обсидианово-изумрудный фон, золотые и ледяные искры/снежинки, обратный отсчет до Нового года, карточки кластеров **RU C0 — RU C4** и быстрые пресеты (`Только RU C2`, `Только RU C3`, `Бан всех`).
- Проверка пинга удалена.
- Вшит локальный `VpnService` (`BlitzVpnService.kt`), который перехватывает DNS-запросы к доменам `login0.tanksblitz.ru` — `login4.tanksblitz.ru` и возвращает `NXDOMAIN` для заблокированных серверов.

## Как собрать APK
1. Распакуй архив в удобную папку на ПК.
2. Открой **Android Studio** -> **Open** и выбери папку `BloodchaosClusterBan`.
3. Дождись синхронизации Gradle.
4. Нажми **Build** -> **Build Bundle(s) / APK(s)** -> **Build APK(s)**.
5. Готовый `app-debug.apk` появится в `app/build/outputs/apk/debug/`.
