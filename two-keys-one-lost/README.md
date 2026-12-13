# Two Keys – One Lost (Fabric, Minecraft Java 1.20.1)

Каждые 5 минут появляется окно с двумя случайными действиями управления.
Выбранное действие отключается до команды `/keys reset`. Мод клиентский — на сервер ставить не нужно.

## Установка (игроку)
1. Установи Java 17 и [Fabric Loader](https://fabricmc.net/use/installer/) для Minecraft 1.20.1.
2. Положи [Fabric API](https://modrinth.com/mod/fabric-api) для 1.20.1 в папку `mods`.
3. Положи `two-keys-one-lost-1.0.0.jar` в ту же папку `mods`.
4. Запусти профиль Fabric.

## Сборка из исходников
1. Установи JDK 17 и Gradle 8.6+ (или скопируй `gradlew`, `gradlew.bat` и папку `gradle/` из шаблона на https://fabricmc.net/develop/template/).
2. В папке проекта выполни `gradle wrapper` (если нет gradlew), затем `./gradlew build` (Windows: `gradlew.bat build`).
3. Готовый файл: `build/libs/two-keys-one-lost-1.0.0.jar` (не бери `-sources`).
4. Для запуска из среды разработки: `./gradlew runClient`.
Если версии в `gradle.properties` устарели, возьми актуальные на https://fabricmc.net/develop/.

## Команды
- `/keys reset` — вернуть все клавиши
- `/keys time <сек>` — интервал между окнами (5–3600), отсчёт начинается заново
- `/keys choosetime <сек>` — сколько даётся на выбор (если не успел — выбирается случайно)
- `/keys round` — начать новый раунд сразу
- `/keys status` — настройки и отключённые клавиши

## Настройки
`config/two_keys_one_lost.json`: `intervalSeconds` (по умолчанию 300), `chooseSeconds`, `showHud`, `pool` (какие действия могут выпасть, например добавь `"key.hotbar.1"`), `disabled`.
Отключённые клавиши сохраняются между запусками игры, пока не выполнишь `/keys reset`.
