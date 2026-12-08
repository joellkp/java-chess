package schach;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import schach.controller.BoardController;
import schach.controller.ConsoleInput;
import schach.controller.MainMenuController;
import schach.controller.NewGameController;
import schach.controller.SettingsController;
import schach.game.Game;
import schach.game.Match;
import schach.game.Player;
import schach.view.MainMenuView;
import schach.view.NewGameView;
import schach.view.SettingsView;
import schach.view.BoardView;

/**
 * The main class which verifies the given arguments and either launches the GUI or console end.
 *
 *
 * @author Gruppe 18
 *
 */
public class Main extends Application
{

    public static Scene scene;

    /**
     * Main method which starts the game with or without GUI
     *
     * @param args arguments
     */
    public static void main( String[] args )
    {
        for ( String s : args )
        {
            if ( s.equals("--no-gui") ) {
                Game.useGUI = false;
            }
            else if ( s.equals("--simple") ) {
                Game.useGUI = false;
                Game.currentMatch = new Match(
                        new Player( Util.WHITE, true ),
                        new Player( Util.BLACK, true ) );
                Game.currentMatch.run();
            }
        }
        if ( Game.useGUI )
        {
            Game.useClocks = false;
            launch( args );
        }
        else { new ConsoleInput().matchStart(); }
    }

    /**
     * Start method for the GUI
     *
     * @param stage the stage for the GUI
     */
    @Override
    public void start( Stage stage )
    {
        stage.getIcons().add( new Image("file:src/main/resources/images/WhiteQueen.png") );

        MainMenuView mainMenuView = new MainMenuView();
        SettingsView settingsView = new SettingsView();
        NewGameView newGameView = new NewGameView();
        BoardView boardView = new BoardView();

        scene = new Scene( mainMenuView, 1600, 900 );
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