# Cat Game: Catch Mark!

## Описание (Description)
Игра, где вам (черному коту) нужно поймать Марка (рыжего кота).
Марк будет убегать от вас. Вы можете толкать коробки.
Если столкнуть коробку в воду, она станет мостом.

## Управление (Controls)
*   **WASD** или **Стрелки**: Перемещение (Move)
*   **E**: Редактор уровня (Level Editor)

### В редакторе (Editor Mode)
*   **Левый клик (Left Click)**: Поставить объект (Place object)
*   **Правый клик (Right Click)**: Удалить объект (Remove object)
*   **1**: Стена (Wall)
*   **2**: Пол (Floor)
*   **3**: Вода (Water)
*   **4**: Коробка (Box)
*   **5**: Игрок (Player)
*   **6**: Враг (Enemy)
*   **S**: Сохранить уровень (Save Level)
*   **L**: Загрузить уровень (Load Level)

## Как запустить (How to Run)

### Linux / Mac
Запустите скрипт `run.sh`:
```bash
chmod +x run.sh
./run.sh
```

### Windows
1. Создайте папку `bin`.
2. Скомпилируйте код:
   ```cmd
   javac -d bin -sourcepath src src/com/catgame/Main.java
   ```
3. Скопируйте папку `resources` из `src` в `bin`.
   (В итоге должно быть `bin\resources\tileset.png` и т.д.)
4. Запустите игру:
   ```cmd
   java -cp bin com.catgame.Main
   ```
