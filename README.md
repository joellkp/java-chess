# Java Chess

Play chess on a JavaFX board or in a text console. Two players can share a computer, or one player can take either colour against the computer. Both interfaces use the same object-oriented game model.

![JavaFX chessboard during the Ruy Lopez opening, with move history on the right](docs/chessboard.png)

## Playing

The board highlights legal moves and can rotate to face the player whose turn it is. Games can be timed or untimed. You can save a game with its clock values, reopen it and use undo or redo to explore a different line. Against the computer, the graphical undo button takes you back to your last decision.

Each piece defines how it moves. Before accepting a move, the game tries it on a copy of the board to check that the moving side's king stays safe. It supports castling, en passant, four promotion choices, checkmate, stalemate and basic insufficient-material draws. Repetition and move-count draws are outside the current rules.

![Main menu of the JavaFX application](docs/main-menu.png)

## Build and run

On Windows with JDK 17, Maven 3.9 and a graphical desktop:

```powershell
mvn clean verify javafx:jlink
.\target\schach\bin\schach.bat
```

Add `--no-gui` to open the console menu. The tests cover the JavaFX controls, clocks, savegames and move generation, including all 197,281 legal sequences of four half-moves from the starting position.


