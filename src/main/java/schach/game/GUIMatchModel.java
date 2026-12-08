package schach.game;

import javafx.scene.Scene;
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
    public void runWithGUI( Scene scene, BoardView bView )
    {
        if ( Game.useClocks )
        {
            bView.drawChessClocks();
            startClocks();
        }
        bView.setSquaresPane( bView.drawBoard() );
        bView.getChildren().add( bView.getSquaresPane() );
        if ( !Game.currentMatch.getTurn().isHuman() )
        {
            Game.currentMatch.getTurn().makeMove();
            bView.update( Game.currentMatch.getHistory().get(0) );
            Game.currentMatch.afterMove( Game.useGUI );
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
    public static void undoMoveInGUI( Move move, BoardView boardView )
    {
        move.undo( Board.SQUARES );
        Game.currentMatch.getHistory().remove( move );
        Game.currentMatch.getRedoableMoves().add( move );

        boardView.getHistory().getItems().set( boardView.getHistory().getItems().indexOf( move ), move );

        if ( move.getToBeBeatenPiece() != null ) { boardView.getBeaten().getItems().remove(boardView.getBeaten().getItems().size() - 1); }

        Game.currentMatch.swapTurn();
        if ( Game.useClocks ) { swapClock(); }
    }

    /**
     * Redoes an undone move in the GUI which happens by clicking a grey move in the history list or the redo button.
     *
     * @param move the move to be redone
     * @param boardView the boardview of the current match
     */
    public static void redoMoveInGUI( Move move, BoardView boardView )
    {
        move.execute( Board.SQUARES );
        Game.currentMatch.getRedoableMoves().remove( move );
        Game.currentMatch.getHistory().add( move );

        boardView.getHistory().getItems().set( boardView.getHistory().getItems().indexOf( move ), move );

        if ( move.getToBeBeatenPiece() != null ) { boardView.getBeaten().getItems().add( move.getToBeBeatenPiece() ); }

        Game.currentMatch.swapTurn();
        if ( Game.useClocks ) { swapClock(); }
    }

    /**
     * Starts the chess clock thread of both players and runs it for the player who's turn it is.
     */
    public void startClocks()
    {
        Match m = Game.currentMatch;

        m.getPlayerOne().getChessClock().start();
        m.getPlayerTwo().getChessClock().start();

        if ( m.getTurn() == m.getPlayerOne() ) { m.getPlayerOne().getChessClock().run(); }
        else { m.getPlayerTwo().getChessClock().run(); }
    }

    /**
     * Runs clock of player who's turn it is and pauses the other one.
     */
    public static void swapClock()
    {
        Match m = Game.currentMatch;

        if ( m.getTurn() == m.getPlayerOne() )
        {
            m.getPlayerTwo().getChessClock().pause();
            m.getPlayerOne().getChessClock().run();
        }
        else
        {
            m.getPlayerOne().getChessClock().pause();
            m.getPlayerTwo().getChessClock().run();
        }
    }


}
