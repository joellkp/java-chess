package schach.game;

import schach.controller.ConsoleInput;
import schach.pieces.Bishop;
import schach.pieces.Knight;
import schach.pieces.Piece;
import schach.view.ConsoleDisplay;

import java.util.ArrayList;
import java.util.List;

/**
 * The match class which contains information about the board and the players.
 * This class runs the match and is therefore the center of the game.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class Match
{

    private final Player playerOne;
    private final Player playerTwo;
    private final ConsoleInput input = new ConsoleInput();
    private final List<Move> history = new ArrayList<>();
    private final List<Move> redoableMoves = new ArrayList<>();
    private Player turn;
    private int status = 0;
    public boolean active = true;

    /**
     * Constructor of a match object.
     *
     * @param playerOne player one
     * @param playerTwo player two
     */
    public Match( Player playerOne, Player playerTwo )
    {
        this.playerOne = playerOne;
        this.playerTwo = playerTwo;
        this.turn = !playerOne.isColor() ? playerOne : playerTwo;
        Board.createBoard();
    }

    /**
     * The method which runs the match and checks for the match's status.
     * Also sends requests to the console.
     */
    public void run()
    {

        if ( Game.useClocks ) { new GUIMatchModel().startClocks(); }
        ConsoleDisplay.displayBoard( Board.SQUARES );
        ConsoleDisplay.displayTurnMessage();
        while ( active )
        {
            // if player is a human, wait for input in console
            if ( turn.isHuman() ) { input.awaitInput(); }
            else { turn.makeMove(); }
            // redoing moves is not possible after a new move has been done
            redoableMoves.clear();

            // display board after a move is done
            ConsoleDisplay.displayBoard( Board.SQUARES );
            System.out.println( "!" + input.getCurrentInput() );

            // after turn check status (check, checkmate, draw) and remove enpassantesquare if needed
            afterMove( Game.useGUI );
            ConsoleDisplay.displayTurnMessage();
        }
        System.out.println( Game.languagePack.getString( "gameOver" )  );
    }

    /**
     * Handles a move and executes it if it is valid.
     *
     * @param m the executed move
     * @param skipAllowedCheck true to skip checking if move is allowed
     * @return true if move executed properly
     */
    public boolean moveHandler( Move m, boolean skipAllowedCheck )
    {
        if ( skipAllowedCheck || m.isAllowed( Board.SQUARES, true ) )
        {
            m.execute( Board.SQUARES );
            if ( m.getToBeBeatenPiece() != null ) { m.beatenPiece(m.getToBeBeatenPiece()); }

            history.add( m );
            return true;
        }
        return false;
    }

    /**
     * Checks for status after a move and swaps turn.
     *
     * @param useGUI true if game uses GUI
     */
    public void afterMove( boolean useGUI )
    {
        if ( !useGUI )
        {
            determineGameStatus();
            handleStatus();
        }

        checkEnPassanteSquare();
        swapTurn();

        if ( Game.useClocks ) { GUIMatchModel.swapClock(); }
        if ( useGUI && !turn.isHuman() ) { turn.makeMove(); }
    }

    /**
     * Swaps turn to the other player.
     */
    public void swapTurn()
    {
        turn = turn == playerOne ? playerTwo : playerOne;
    }

    /**
     * Checks the game's status (in check, checkmate, draw).
     */
    public void determineGameStatus()
    {
        status = 0;
        try
        {
            if ( isCheck() )
            {
                status = 1;
                if ( isCheckMate() )
                {
                    status = 2;
                    return;
                }
            }
            if ( isRemi() ) { status = 3; }
        }
        catch (Throwable ignored) { }
    }

    /**
     * Handler for the match status for nogui.
     */
    public void handleStatus()
    {
        switch ( status )
        {
            case 1:
                break;
            case 2:
            case 3:
                active = false;
                break;
        }

        ConsoleDisplay.displayStatusMessage( status );
    }

    /**
     * Checks if the opponent's king is in check.
     *
     * @return true if opponent's king is in check
     */
    public boolean isCheck()
    {
        try
        {
            boolean playerColor = turn == playerOne;
            Piece king = playerColor ? Board.BLACK_KING : Board.WHITE_KING;
            return king.getSquare().isThreatened(Board.SQUARES, !playerColor, true);
        }
        catch (Throwable ignored) { }
        return false;
    }

    /**
     * Checks if the opponent's king is checkmate.
     *
     * @return true if opponent's king is checkmate.
     */
    public boolean isCheckMate()
    {
        boolean playerColor = turn == playerOne;
        List<Piece> pieces = playerColor ? Board.BLACK_PIECES : Board.WHITE_PIECES;
        Move oMove = Piece.move;
        try
        {
            for ( Piece p : pieces )
            {
                List<Square> movableFields = p.getMovableFields(Board.SQUARES);
                if ( movableFields.size() > 0 ) { return false; }
            }
        }
        catch (Throwable ignored) { }
        finally { Piece.move = oMove; }
        return true;
    }

    /**
     * Checks if the game is a draw.
     *
     * @return true if the game is a draw
     */
    public boolean isRemi()
    {
        return Board.WHITE_PIECES.size() == 1 && Board.BLACK_PIECES.size() == 1
                || Board.WHITE_PIECES.size() == 1 && Board.BLACK_PIECES.size() == 2 && Board.listContains(true, Bishop.class) ^ Board.listContains(true, Knight.class)
                || Board.BLACK_PIECES.size() == 1 && Board.WHITE_PIECES.size() == 2 && Board.listContains(false, Bishop.class) ^ Board.listContains(false, Knight.class);
    }

    /**
     * Resets the en passant Square after the move of the opponent if it exists
     */
    public void checkEnPassanteSquare()
    {
        try
        {
            if ( Board.enPassanteSquare != null && (turn == playerOne && Board.enPassanteSquare.getY() == 5)
                    || turn == playerTwo && Board.enPassanteSquare.getY() == 2 )
            {
                Board.enPassanteSquare = null;
            }
        }
        catch (Throwable ignored) { }
    }

    /**
     * Getter method to get the history of the match
     *
     * @return list of moves
     */
    public List<Move> getHistory()
    {
        return this.history;
    }

    /**
     * Getter method to get the list of redoable moves of the match
     *
     * @return list of redoable moves
     */
    public List<Move> getRedoableMoves() {
        return redoableMoves;
    }

    /**
     * Getter method to get the match's turn player.
     *
     * @return player The player who's turn it is
     */
    public Player getTurn()
    {
        return turn;
    }

    /**
     * Setter method to set the match's turn.
     *
     * @param turn The player who's turn it shall be
     */
    public void setTurn( Player turn )
    {
        this.turn = turn;
    }

    /**
     * Getter method to get the first player.
     *
     * @return player one
     */
    public Player getPlayerOne()
    {
        return playerOne;
    }

    /**
     * Getter method to get the second player.
     *
     * @return player two
     */
    public Player getPlayerTwo()
    {
        return playerTwo;
    }

    /**
     * Getter method to get the second player.
     *
     * @return player two
     */
    public int getStatus()
    {
        return status;
    }

    /**
     * Setter method for the games status
     *
     * @param status the status of the game
     */
    public void setStatus(int status) {
        this.status = status;
    }

    /**
     * Getter method to get the console input object.
     *
     * @return the console input object
     */
    public ConsoleInput getInput()
    {
        return input;
    }


}
