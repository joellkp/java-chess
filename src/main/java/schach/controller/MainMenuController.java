package schach.controller;

import java.io.File;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import schach.game.GUIMatchModel;
import schach.game.SaveGame;
import schach.view.BoardView;
import schach.view.MainMenuView;
import schach.view.NewGameView;
import schach.view.SettingsView;

/**
 * The main menu controller class which handles the controls of the main menu.
 *
 *
 * @author Gruppe 18
 *
 */
public class MainMenuController {

    /**
     * Constructor for the MainMenuController.
     *
     * @param mainMenuView View of the main menu
     * @param newGameView View of new game settings
     * @param settingsView View of the game settings
     * @param scene the scene of the GUI
     */
    public MainMenuController(
            MainMenuView mainMenuView, NewGameView newGameView, SettingsView settingsView, Scene scene) {

        mainMenuView.getNewGame().setOnAction(event -> scene.setRoot(newGameView));

        mainMenuView.getLoadGame().setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                FileChooser fileChooser = new FileChooser();
                File file = fileChooser.showOpenDialog(scene.getWindow());
                if (file != null) {
                    try {
                        SaveGame.load(file.toPath());
                    } catch (java.io.IOException e) {
                        new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR, e.getMessage())
                                .showAndWait();
                        return;
                    }
                    BoardView bView = new BoardView();
                    new BoardController(mainMenuView, settingsView, bView, scene);
                    new GUIMatchModel().runWithGUI(scene, bView);
                }
            }
        });

        mainMenuView.getSettings().setOnAction(event -> {
            settingsView.setLastPane(mainMenuView);
            scene.setRoot(settingsView);
        });
    }
}
