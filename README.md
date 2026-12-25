# Tactical Gear 3D (Forge 1.20.1)
## Получить jar
1. Создайте репозиторий на GitHub и загрузите содержимое этой папки (вместе с .github).
2. Вкладка Actions -> Build mod -> дождитесь зелёной галочки.
3. Внизу страницы запуска скачайте артефакт tacgear-jar и положите jar в папку mods.

## Перенос на другие версии
core/ не зависит от Minecraft. Переписывать нужно остальные классы (особенно client/MeshArmorModel), gradle.properties, mods.toml и пути/формат data.

## Версия 1.1
- Рюкзак: нужен мод Curios API (Forge 1.20.1). Рюкзак кладётся в слот «Спина».
- Тепловизор: клавиша G. Шлемы: US Marine, Arctic, Black Multicam, Night Ops, Desert, Urban.
- С шейдерами Oculus зелёный фильтр может не работать.
