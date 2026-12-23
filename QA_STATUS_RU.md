# MINOV CLIENT v0.6.5 — статус QA

## Реализовано в исходниках
- KillAura: базовая атака по ближайшему видимому игроку, диапазон, задержка и режим поворота.
- HUD: watermark, FPS, координаты, Target HUD, keybinds, cooldowns, target glow.
- Movement: Sprint Assist.
- World: Fullbright (через клиентскую gamma).
- Camera: No Bobbing и Zoom (временно задают FOV 30°).
- Inventory: Inventory HUD и Armor HUD.
- Interface: ArrayList включённых модулей, Custom Crosshair, переключатель Watermark.
- Настройки перечисленных модулей сохраняются в config/minov-client.properties.

## Не реализовано
Остальные ранее задуманные функции не представлены как рабочие переключатели в GUI. В частности, полноценные ESP разных типов, косметические модели, FreeLook, SafeWalk, Step Assist, AutoSort, Item Physics и дополнительные анимации не входят в эту сборку.

## Проверка
ZIP проверен на целостность. Gradle build и запуск в Minecraft не подтверждены в этой среде; проект не содержит Gradle Wrapper, а установленный Gradle недоступен. Перед использованием соберите проект JDK 21 + Gradle и проверьте в Minecraft 1.21.11.

## Ограничения
- KillAura — базовая клиентская реализация, не античит-обход и не гарантия совместимости с серверами.
- Zoom временно меняет FOV и восстанавливает сохранённое значение при выключении; ручное изменение FOV во время активного Zoom может быть перезаписано.
- ArrayList отображает только реализованные активные модули.
