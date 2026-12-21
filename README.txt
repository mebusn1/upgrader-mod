ЯК ОТРИМАТИ .JAR (без встановлення чого-небудь на ПК)
1. Зареєструйся на github.com, натисни "New repository" (назва будь-яка, Public).
2. У новому репозиторії: "uploading an existing file" -> перетягни ВСЮ розпаковану папку
   (разом з прихованою .github) -> Commit changes.
3. Вкладка Actions -> "Build mod" -> дочекайся зеленої галочки (2-5 хв).
4. Відкрий збірку -> внизу Artifacts -> скачай "upgrader-jar" (zip), всередині файл upgrader-1.0.0.jar
   (НЕ той, що з "-sources").

ATERNOS
1. Software: Fabric, версія 1.21.11 (якщо такої немає в списку - зачекай, поки Aternos додасть).
2. Вкладка Mods -> завантаж upgrader-1.0.0.jar І Fabric API (завантаж з modrinth.com/mod/fabric-api для 1.21.11).
3. Запусти сервер. Гравці теж мають поставити Fabric + Fabric API + цей мод у свої mods.
4. Команда видачі в грі: /upgrader give  (або /give @s upgrader:upgrader)
