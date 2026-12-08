package schach.controller;

import schach.Util;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;

import schach.game.Game;
import schach.game.Match;
import schach.game.Move;
import schach.game.SaveGame;
import schach.game.Square;
import schach.game.GUIMatchModel;
import schach.game.Board;

import schach.view.MainMenuView;
import schach.view.SettingsView;
import schach.view.BoardView;

import java.util.List;

/**
 * The board controller class which handles the controls of a running match.
 *
 *
 * @author Gruppe 18
 *
 */
public class BoardController
{

    public static Square selectedSquare = null;
    public static Move currentMove = null;

    public static void clearSelection() {
        selectedSquare = null;
        currentMove = null;
    }

    /**
     * Constructor for the BoardController.
     *
     * @param mainMenuView View of the main menu
     * @param settingsView View of the settings
     * @param boardView View of the board
     * @param scene the scene of the GUI
     */
    public BoardController( MainMenuView mainMenuView, SettingsView settingsView, BoardView boardView, Scene scene )
    {

        boardView.getBtnSettings().setOnAction( event ->
        {
            settingsView.setLastPane( boardView );
            scene.setRoot( settingsView );
        } );

        boardView.getBtnExitGame().setOnAction( event ->
        {
            boardView.reset();
            Game.reset();
            scene.setRoot( mainMenuView );
        } );

        boardView.getSave().setOnAction(event -> {
            try {
                SaveGame.save(Game.currentMatch);
            } catch (java.io.IOException e) {
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR, e.getMessage()).showAndWait();
            }
        });

        boardView.getPauseClock().setOnAction( event ->
        {
            if (Game.currentMatch.isFinished()) return;
            Game.currentMatch.togglePause();
            GUIMatchModel.swapClock();
            String icon = Game.currentMatch.isPaused() ? "continue.png" : "pause.png";
            ImageView image = new ImageView(Util.imageUrl(icon));
            image.setFitWidth(20);
            image.setFitHeight(20);
            boardView.getPauseClock().setGraphic(image);
            boardView.redrawBoard();
        } );

        clearSelection();
        boardView.getUndo().setOnAction(event -> navigateHistory(boardView, true, null));
        boardView.getRedo().setOnAction(event -> navigateHistory(boardView, false, null));
    }

    /**
     * Handles the action event of a button and stores the first selected square. If a second one is selected, it tries to execute the move.
     *
     * @param event ActionEvent from the button
     */
    public static void squareButton( ActionEvent event )
    {
        Button button = ( Button ) event.getSource();
        BoardView boardView = ( BoardView ) button.getParent().getParent();
        Square selected = Board.SQUARES[Integer.parseInt(button.getId().split(" ")[0])][Integer.parseInt(button.getId().split(" ")[1])];

        if (!Game.currentMatch.isActive() || !Game.currentMatch.getTurn().isHuman()) return;
        if ( selectedSquare == null && !selected.isEmpty() && selected.getPiece().isColor() == Game.currentMatch.getTurn().isColor()
                && selected.getPiece().getMovableFields(Board.SQUARES).size() > 0 )
        {
            selectedSquare = selected;
            if ( Game.settingHighlightSquares ) { boardView.drawHighLights( selectedSquare ); }
        }
        else if (selectedSquare != null)
        {
            currentMove = new Move( Game.currentMatch.getTurn().isColor(), selectedSquare, selected );

            if (currentMove.isAllowed(Board.SQUARES, true)) {
                if (currentMove.getType() == Move.PROMOTION) {
                    javafx.scene.control.ChoiceDialog<String> dialog = new javafx.scene.control.ChoiceDialog<>(
                            "Queen", "Queen", "Rook", "Bishop", "Knight");
                    dialog.setHeaderText("Promote pawn");
                    java.util.Optional<String> selectedPiece = dialog.showAndWait();
                    if (selectedPiece.isEmpty()) return;
                    currentMove.setPromotion(selectedPiece.get().charAt(0));
                }
                if (Game.currentMatch.moveHandler(currentMove, true)) {
                    executeMoveInGUI(boardView);
                }
            }
            else if ( !Game.settingSelectOnePiece ) { selectedSquare = null; }
            boardView.redrawBoard();
        }
    }

    /**
     * Executes a move in the GUI via the boardcontroller and view.
     *
     * @param boardView the boardview of the current match
     */
    public static void executeMoveInGUI( BoardView boardView )
    {
        BoardController.selectedSquare = null;
        boardView.update( currentMove );
        Game.currentMatch.afterMove( Game.useGUI );
        if ( Game.currentMatch.isActive() && !Game.currentMatch.getTurn().isHuman() )
        {
            currentMove = Game.currentMatch.getHistory().get( Game.currentMatch.getHistory().size() - 1 );
            boardView.update( currentMove );
            Game.currentMatch.afterMove(Game.useGUI);
        }
        if ( !Game.currentMatch.getRedoableMoves().isEmpty() )
        {
            for ( Move move : Game.currentMatch.getRedoableMoves() )
            {
                boardView.getHistory().getItems().remove( move );
            }
            Game.currentMatch.getRedoableMoves().clear();
        }
    }

    /**
     * Undoes moves until selected one.
     *
     * @param event the mouse event
     */
    public static void historyEventHandler( MouseEvent event )
    {
        ListView<Move> history = (ListView) event.getSource();
        BoardView boardView = (BoardView) history.getParent();
        Move move = history.getSelectionModel().getSelectedItem();
        if (move == null || Game.currentMatch.isPaused() || Game.currentMatch.getTimedOutPlayer() != null) return;
        navigateHistory(boardView, Game.currentMatch.getHistory().contains(move), move);
    }

    /** In a computer game the board returns to a human decision, including the recorded reply. */
    private static void navigateHistory(BoardView view, boolean undo, Move selected) {
        Match match = Game.currentMatch;
        if (match.isPaused() || match.getTimedOutPlayer() != null) return;
        List<Move> moves = undo ? match.getHistory() : match.getRedoableMoves();
        int index = selected == null ? moves.size() - 1 : moves.indexOf(selected);
        if (index < 0) return;
        if (undo) {
            while (index >= 0 && !isHumanMove(match, moves.get(index))) index--;
            if (index < 0) return;
        }
        while (moves.size() > index) {
            Move move = moves.get(moves.size() - 1);
            if (undo) GUIMatchModel.undoMoveInGUI(move, view);
            else GUIMatchModel.redoMoveInGUI(move, view);
        }
        if (!undo && match.isActive() && !match.getTurn().isHuman() && !moves.isEmpty()) {
            GUIMatchModel.redoMoveInGUI(moves.get(moves.size() - 1), view);
        }
        view.redrawBoard();
    }

    private static boolean isHumanMove(Match match, Move move) {
        return (move.isPlayerColor() == match.getPlayerOne().isColor()
                ? match.getPlayerOne() : match.getPlayerTwo()).isHuman();
    }
}
