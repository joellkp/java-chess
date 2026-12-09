package schach.controller;

import javafx.scene.Scene;
import schach.Util;
import schach.game.ChessClock;
import schach.game.GUIMatchModel;
import schach.game.Game;
import schach.game.Match;
import schach.game.Player;
import schach.view.BoardView;
import schach.view.MainMenuView;
import schach.view.NewGameView;
import schach.view.SettingsView;

/**
 * The new game controller class which handles the controls of creating a new match.
 *
 *
 * @author Gruppe 18
 *
 */
public class NewGameController {

    private final Player playerOne = new Player(Util.WHITE, true);
    private final Player playerTwo = new Player(Util.BLACK, true);
    private boolean ready = false;

    /**
     * Constructor for the new game controller.
     *
     * @param mainMenuView View of the main menu
     * @param newGameView View of the new game settings
     * @param settingsView View of the game settings
     * @param scene the scene of the GUI
     */
    public NewGameController(
            MainMenuView mainMenuView, NewGameView newGameView, SettingsView settingsView, Scene scene) {

        newGameView.getSettings().setOnAction(event -> {
            settingsView.setLastPane(newGameView);
            scene.setRoot(settingsView);
        });

        newGameView.getChooseOpponent().setOnAction(event -> {
            if (newGameView.getChooseOpponent().getValue().equals(Game.languagePack.getString("computer"))) {
                playerTwo.setHuman(false);
                newGameView.showChooseColor(true);

                if (!ready) {
                    newGameView.showStartButton(false);
                }
            } else {
                playerTwo.setHuman(true);
                playerOne.setColor(false);
                playerTwo.setColor(true);
                newGameView.showChooseColor(false);
                newGameView.showStartButton(true);
            }
        });

        newGameView.getChooseColor().setOnAction(event -> {
            playerOne.setColor(newGameView.getChooseColor().getValue().equals(Game.languagePack.getString("black")));
            playerTwo.setColor(!newGameView.getChooseColor().getValue().equals(Game.languagePack.getString("black")));
            ready = true;
            newGameView.showStartButton(true);
        });

        newGameView.getBtnBack().setOnAction(event -> scene.setRoot(mainMenuView));

        newGameView.getBtnStart().setOnAction(event -> {
            Game.useClocks = newGameView.getUseClocks().isSelected();
            Game.currentMatch = new Match(playerOne, playerTwo);

            Game.currentMatch
                    .getPlayerOne()
                    .setChessClock(new ChessClock(
                            (int) newGameView.getChessClockOne().getDuration().toMinutes(),
                            newGameView.getChessClockOne().getDuration().toSecondsPart()));
            Game.currentMatch
                    .getPlayerTwo()
                    .setChessClock(new ChessClock(
                            (int) newGameView.getChessClockTwo().getDuration().toMinutes(),
                            newGameView.getChessClockTwo().getDuration().toSecondsPart()));

            BoardView bView = new BoardView();
            new BoardController(mainMenuView, settingsView, bView, scene);
            new GUIMatchModel().runWithGUI(scene, bView);
        });
    }
}
