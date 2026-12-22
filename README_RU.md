# Minov Client — Fabric 1.21.11

Updated starter source project:
- Right Shift opens a real ClickGUI.
- GUI buttons toggle KillAura and the on-screen HUD.
- HUD overlay displays Minov branding and feature status.
- R toggles KillAura; H toggles HUD.
- KillAura targets the nearest other player within 3.2 blocks and uses the vanilla attack-strength cooldown.

Safety / limitations:
- This is client-side source code, not a prebuilt or tested JAR.
- The source was reviewed for obvious credential theft, network exfiltration, and hidden download behavior; none was found in these files. This is not a formal security audit.
- I have not run Gradle or launched Minecraft here, so API/build compatibility is not yet verified.
- KillAura may violate multiplayer server rules and cause a ban. Use only in single-player or where explicitly permitted.
- No Microsoft login, token handling, telemetry, updater, or external network client code is included.

## Build on Windows
1. Install JDK 21.
2. Open this folder in IntelliJ IDEA and import it as a Gradle project.
3. If Gradle is installed, run `gradle wrapper` once to generate the wrapper.
4. Run `gradlew.bat build`.
5. If successful, the JAR will be in `build/libs/`.
6. Install Fabric Loader and the matching Fabric API, then put the JAR into `.minecraft/mods`.

If the build reports an API or mapping error, send the full error text; the project needs a compile pass against the exact Fabric 1.21.11 toolchain.

## Сборка через GitHub Actions (без BAT-файлов)
1. Создай новый пустой репозиторий на GitHub.
2. Распакуй архив и загрузи **содержимое** папки `MinovClient-Fabric-1.21.11` в репозиторий. Файл `.github/workflows/build.yml` тоже должен попасть в репозиторий.
3. Открой вкладку **Actions** и выбери workflow **Build Minov Client**.
4. Нажми **Run workflow** (или сделай push в ветку `main`, чтобы сборка стартовала автоматически).
5. Дождись завершения. Если рядом с запуском зелёная галочка, открой его и скачай artifact `minov-client-jar` внизу страницы.
6. Внутри скачанного ZIP будет JAR-файл. Помести его в папку `.minecraft/mods` вместе с Fabric API подходящей версии.

Если сборка завершилась красным крестиком, открой шаг **Build mod**, скопируй ошибку и пришли её — по ней можно будет исправить проект.

**Важно:** workflow автоматизирует сборку, но не подтверждает заранее, что исходники совместимы с Minecraft/Fabric 1.21.11. Проект ещё не был успешно собран и проверен в игре. Не устанавливай JAR, если сборка завершилась ошибкой.


## Версия v0.3 — интерфейс
- Добавлено кастомное главное меню с одиночной игрой, сетевой игрой, настройками и выходом.
- Обновлён HUD: FPS, координаты и статус KillAura.
- Обновлён ClickGUI в чёрно-жёлтом стиле.
- Главное меню подключено через клиентский Mixin.

**Важно:** исходники ещё не проверены реальной сборкой Gradle и запуском Minecraft. Перед использованием проверьте результат GitHub Actions; при ошибке сборки пришлите лог.


## Исправления проверки v0.3.1
- Исправлена регистрация категории клавиш под API Minecraft 1.21.11 (`KeyMapping.Category`).
- Добавлены переводы названий клавиш на русский и английский.
- Обновлена версия мода до 0.3.0.
- Указаны существующие на 21.12.2026 версии Fabric Loader 0.18.3, Fabric Loom 1.14.8 и Fabric API 0.140.2+1.21.11.

Сборка и запуск в этой среде не выполнены: Gradle и сетевой доступ к репозиториям отсутствуют. Поэтому совместимость проверена по исходникам и опубликованной документации API, но успешный запуск пока не подтверждён.


## v0.3.2 — обновлённое главное меню
- Переработана композиция главного меню по согласованному концепту: крупный текстовый логотип MINOV CLIENT без маскота, центральные игровые кнопки, правый rail категорий, карточки статуса и приветствия.
- Визуальные декоративные элементы рисуются кодом; отдельный фон/логотип-файл не добавлялся.
- Сборка и запуск в Minecraft всё ещё требуют проверки Gradle/GitHub Actions.

## v0.3.3 — меню без маскота
- Убран нарисованный пингвин: в главном меню осталось текстовое название MINOV CLIENT.
- Синхронизирован номер версии мода и подпись в меню: 0.3.3.


## v0.3.5 — настройки KillAura и HUD

- KillAura: настраиваемая дальность (2.5–5.0 блока), задержка между попытками атаки (5–15 тиков), фильтр целей (игроки/выключено).
- Ротации: Snap (мгновенное наведение), Smooth (плавное наведение), None (без наведения).
- HUD: отдельные переключатели FPS и координат.
- Все параметры доступны в ClickGUI по Right Shift.
- Режимов обхода античита нет; совместимость с конкретными серверами не гарантируется.


### v0.3.5
- Добавлены Target HUD, Keybinds HUD, Cooldowns HUD и Player ESP.


### v0.3.5
- Добавлены Target HUD, Keybinds HUD, Cooldowns HUD и Player ESP.


## v0.3.6
- Добавлен верхний watermark MINOV CLIENT с мягкой пульсацией жёлтого акцента.
- Добавлены лёгкие анимации акцента Target HUD.


## v0.3.7 — HUD Presets
- Добавлены четыре оригинальных варианта HUD: MINOV, COMPACT, CLASSIC и ARENA.
- Переключение стиля HUD доступно в ClickGUI.
- Варианты вдохновлены разными PvP-клиентами, но имеют собственную компоновку и оформление.


## v0.3.8 — исправления логики (сборка не подтверждена)
- Синхронизирован номер версии Gradle и metadata мода: 0.3.8.
- Исправлено обновление текущей цели: цель HUD/ESP обновляется каждый тик, а не только после окончания задержки атаки.
- ESP теперь подсвечивает только выбранную цель KillAura; подсветка снимается при смене цели или отключении функции/режима.
- Workflow переименован под версию 0.3.8.

**Проверка:** исходники и ZIP проверены на целостность, но Gradle build и запуск Minecraft не выполнены, поскольку Gradle отсутствует в среде. Нельзя считать эту версию подтверждённо рабочей до успешной сборки и игрового теста.


## Статус функций v0.4.1

Разделы Animations, Camera, Cosmetics, World, Combat Visuals, Movement, Inventory, Interface и Fun присутствуют в ClickGUI как переключатели-заготовки. Их наличие в меню не означает, что соответствующие игровые эффекты уже реализованы. Реально работающие функции нужно проверять отдельно в игре.

Сборка в этой среде не запускалась: для подтверждения совместимости требуется успешный запуск GitHub Actions и тест в Minecraft 1.21.11 с Fabric.


## v0.5.0 — обновлённая панель управления

- Добавлены отдельные разделы Combat и HUD.
- В Combat выведены рабочие настройки существующей KillAura: включение, фильтр игроков, дальность, задержка атаки и режим ротации.
- В HUD выведены рабочие переключатели HUD, FPS, координат, Target HUD, Target ESP, Keybind HUD и Cooldowns HUD, а также выбор одного из четырёх HUD-пресетов.
- Обновлены версия мода и имя артефакта GitHub Actions до 0.5.0.

**Важно:** это первый этап v0.5.0, а не реализация всего ранее согласованного списка. Остальные разделы и функции, которые в v0.4.1 были переключателями-заготовками, всё ещё не реализованы. Сборка и запуск Minecraft в этой среде не выполнены; совместимость должна быть подтверждена GitHub Actions и игровым тестом. KillAura используй только там, где автоматизация разрешена правилами сервера.
