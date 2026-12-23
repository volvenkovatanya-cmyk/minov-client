# MINOV CLIENT v0.6.9 — исправления ошибок сборки

Исправлены ошибки, показанные в GitHub Actions для версии 0.6.8:

- Добавлена перегрузка clamp для double, чтобы настройки range/delay/rotationSpeed не приводили к конфликту double/float.
- Проверка Sprint Assist переведена на состояние клавиши движения вперёд через client.options.keyUp.
- Armor HUD получает броню через getItemBySlot(EquipmentSlot), а не через недоступное поле inventory.armor.
- Обработчик клика MinovScreen обновлён под MouseButtonEvent и сигнатуру Screen.mouseClicked(MouseButtonEvent, boolean) для актуальных mappings.

Проверено: исходный ZIP распакован, изменения внесены, архив создан. Полная Gradle-сборка здесь не запускалась, поэтому успешную компиляцию пока нельзя гарантировать. Запустите GitHub Actions и пришлите новый лог, если останутся ошибки.
