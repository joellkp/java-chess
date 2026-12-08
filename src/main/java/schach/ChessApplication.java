package schach;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import schach.controller.BoardController;
import schach.controller.MainMenuController;
import schach.controller.NewGameController;
import schach.controller.SettingsController;
import schach.view.BoardView;
import schach.view.MainMenuView;
import schach.view.NewGameView;
import schach.view.SettingsView;

/** JavaFX entry point for the desktop chess client. */
public class ChessApplication extends Application {
    /**
     * Start method for the GUI
     *
     * @param stage the stage for the GUI
     */
    @Override
    public void start( Stage stage )
    {
        stage.getIcons().add( new Image(Util.imageUrl("WhiteQueen.png")) );

        MainMenuView mainMenuView = new MainMenuView();
        SettingsView settingsView = new SettingsView();
        NewGameView newGameView = new NewGameView();
        BoardView boardView = new BoardView();

        Scene scene = new Scene( mainMenuView, 1600, 900 );
        stage.setTitle( "Chess" );
        scene.getStylesheets().add( getClass().getResource("stylesheet.css").toString() );
        new MainMenuController( mainMenuView, newGameView, settingsView, scene );
        new SettingsController( mainMenuView, settingsView, boardView, scene );
        new NewGameController( mainMenuView, newGameView, settingsView, scene );
        new BoardController( mainMenuView, settingsView, boardView, scene );

        stage.setScene( scene );
        stage.show();
    }
}