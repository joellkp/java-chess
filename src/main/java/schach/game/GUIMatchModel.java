package schach.game;

import javafx.scene.Scene;
import schach.controller.BoardController;
import schach.view.BoardView;

/**
 * The class handles and sets the game in the GUI.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class GUIMatchModel {

    /**
     * If game runs with GUI, need to manually check if it's the first turn for AI.
     *
     * @param scene the scene of the GUI
     * @param bView the boardView of the GUI
     */
    public void runWithGUI(Scene scene, BoardView bView) {
        if (Game.useClocks) {
            Game.currentMatch.restoreClockResult();
            bView.drawChessClocks();
            if (Game.currentMatch.isActive()) startClocks();
        }
        bView.setSquaresPane(bView.drawBoard());
        bView.getChildren().add(bView.getSquaresPane());
        BoardController.clearSelection();
        bView.handleStatus(
                Game.currentMatch.getStatus(), Game.currentMatch.getTurn().isColor());
        bView.getHistory().getItems().setAll(Game.currentMatch.getHistory());
        bView.getBeaten().getItems().setAll(Board.BEATEN_PIECES);
        if (Game.currentMatch.isActive() && !Game.currentMatch.getTurn().isHuman()) {
            Game.currentMatch.getTurn().makeMove();
            bView.update(Game.currentMatch
                    .getHistory()
                    .get(Game.currentMatch.getHistory().size() - 1));
            Game.currentMatch.afterMove(Game.useGUI);
            bView.redrawBoard();
        }
        scene.setRoot(bView);
    }

    /**
     * Undoes a move in the GUI which happens by clicking a colored move in the history list or the undo button.
     *
     * @param move the move to be undone
     * @param boardView the boardview of the current match
     */
    public static void undoMoveInGUI(Move move, BoardView boardView) {
        Game.currentMatch.undoLastMove();
        BoardController.clearSelection();

        boardView.getHistory().getItems().set(boardView.getHistory().getItems().indexOf(move), move);

        if (move.getToBeBeatenPiece() != null) {
            boardView
                    .getBeaten()
                    .getItems()
                    .remove(boardView.getBeaten().getItems().size() - 1);
        }

        boardView.handleStatus(
                Game.currentMatch.getStatus(), Game.currentMatch.getTurn().isColor());
        if (Game.useClocks) swapClock();
    }

    /**
     * Redoes an undone move in the GUI which happens by clicking a grey move in the history list or the redo button.
     *
     * @param move the move to be redone
     * @param boardView the boardview of the current match
     */
    public static void redoMoveInGUI(Move move, BoardView boardView) {
        Game.currentMatch.redoLastMove();
        BoardController.clearSelection();

        boardView.getHistory().getItems().set(boardView.getHistory().getItems().indexOf(move), move);

        if (move.getToBeBeatenPiece() != null) {
            boardView.getBeaten().getItems().add(move.getToBeBeatenPiece());
        }

        boardView.handleStatus(
                Game.currentMatch.getStatus(), Game.currentMatch.getTurn().isColor());
        if (Game.useClocks) swapClock();
    }

    /**
     * Starts the chess clock thread of both players and runs it for the player who's turn it is.
     */
    public void startClocks() {
        Match m = Game.currentMatch;

        m.getPlayerOne().getChessClock().start();
        m.getPlayerTwo().getChessClock().start();

        if (m.getTurn() == m.getPlayerOne()) {
            m.getPlayerOne().getChessClock().run();
        } else {
            m.getPlayerTwo().getChessClock().run();
        }
    }

    /**
     * Runs clock of player who's turn it is and pauses the other one.
     */
    public static void swapClock() {
        Match m = Game.currentMatch;

        if (!m.isActive()) {
            m.getPlayerOne().getChessClock().pause();
            m.getPlayerTwo().getChessClock().pause();
            return;
        }
        m.getPlayerOne().getChessClock().start();
        m.getPlayerTwo().getChessClock().start();
        if (m.getTurn() == m.getPlayerOne()) {
            m.getPlayerTwo().getChessClock().pause();
            m.getPlayerOne().getChessClock().run();
        } else {
            m.getPlayerOne().getChessClock().pause();
            m.getPlayerTwo().getChessClock().run();
        }
    }
}
