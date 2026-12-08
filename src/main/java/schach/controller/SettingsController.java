package schach.controller;

import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import schach.game.Board;
import schach.game.Game;
import schach.view.BoardView;
import schach.view.MainMenuView;
import schach.view.NewGameView;
import schach.view.SettingsView;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * The settings controller class which handles the controls of the game settings.
 *
 *
 * @author Gruppe 18
 *
 */
public class SettingsController
{

    public static BoardView bView = null;

    /**
     * Constructor for the settings.
     *
     * @param settingsView View of the settings
     * @param mainMenuView View of the main menu
     * @param boardView View of the board
     * @param scene the scene of the GUI
     */
    public SettingsController( MainMenuView mainMenuView, SettingsView settingsView, BoardView boardView, Scene scene )
    {

        bView = boardView;

        settingsView.getBtnBack().setOnAction( event ->
                {
                    boardView.reset();
                    Game.reset();
                    scene.setRoot( mainMenuView );
                } );

        settingsView.getBtnGame().setOnAction(event -> {
            scene.setRoot(settingsView.getLastPane());
            if (settingsView.getLastPane() instanceof BoardView && Game.currentMatch != null) {
                BoardView gameBoard = (BoardView) settingsView.getLastPane();
                gameBoard.handleStatus(Game.currentMatch.getStatus(), Game.currentMatch.getTurn().isColor());
                gameBoard.redrawBoard();
            }
        });

        // Event Handler for setting show if in check
        settingsView.getChooseIfCheck().setOnAction( event ->
        {
            CheckBox chB = ( CheckBox ) event.getSource();
            Game.settingShowCheck = chB.selectedProperty().getValue();
        } );

        // Event Handler for setting rotate board after move
        settingsView.getChooseIfFlip().setOnAction( event ->
        {
            CheckBox chB = ( CheckBox ) event.getSource();
            Game.settingRotateBoard = chB.selectedProperty().getValue();
        } );

        // Event Handler for setting highlight moves
        settingsView.getChooseIfMovesVisible().setOnAction( event ->
        {
            CheckBox chB = ( CheckBox ) event.getSource();
            Game.settingHighlightSquares = chB.selectedProperty().getValue();
        } );

        // Event Handler for setting select one piece
        settingsView.getChooseIfSelectOnePiece().setOnAction( event ->
        {
            CheckBox chB = ( CheckBox ) event.getSource();
            Game.settingSelectOnePiece = chB.selectedProperty().getValue();
        } );

        // Event Handler for language
        settingsView.getChooseLanguage().setOnAction( event ->
        {
            ComboBox cB = ( ComboBox ) event.getSource();
            if ( cB.getSelectionModel().getSelectedItem().equals("Deutsch") ) { Game.languagePack = ResourceBundle.getBundle( "language.MessagesBundle", new Locale("de", "DE") ); }
            else if ( cB.getSelectionModel().getSelectedItem().equals("English") ) { Game.languagePack = ResourceBundle.getBundle( "language.MessagesBundle", new Locale("en", "US") ); }
            else { Game.languagePack = ResourceBundle.getBundle( "language.MessagesBundle", new Locale("ar", "AE") ); }

            reloadView( scene, settingsView );
        } );
    }

    /**
     * Reloads the views when changing a language.
     *
     * @param scene the scene of the GUI
     * @param settingsView the view of the settings of the GUI
     */
    public static void reloadView( Scene scene, SettingsView settingsView )
    {
        MainMenuView mainMenuV = new MainMenuView();
        SettingsView settingsV = new SettingsView();
        NewGameView newGameV = new NewGameView();

        bView = new BoardView();
        if (Game.currentMatch != null)
        {
            bView.setSquaresPane( bView.drawBoard() );
            bView.getChildren().add( bView.getSquaresPane() );
            bView.getHistory().getItems().addAll( Game.currentMatch.getHistory() );
            bView.getBeaten().getItems().addAll( Board.BEATEN_PIECES );
            if ( Game.useClocks ) { bView.drawChessClocks(); }
            bView.redrawBoard();
        }

        if ( settingsView.getLastPane().getClass().getSimpleName().equals( "MainMenuView" ) )
        {
            settingsV.setLastPane( mainMenuV );
        }
        else if ( settingsView.getLastPane().getClass().getSimpleName().equals( "NewGameView" ) )
        {
            settingsV.setLastPane( newGameV );
        }
        else { settingsV.setLastPane( bView ); }

        new MainMenuController( mainMenuV, newGameV, settingsV, scene );
        new SettingsController( mainMenuV, settingsV, bView, scene );
        new NewGameController( mainMenuV, newGameV, settingsV, scene );
        new BoardController( mainMenuV, settingsV, bView, scene );
        scene.setRoot( settingsV );
    }
}
