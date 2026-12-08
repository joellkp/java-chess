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
    public volatile boolean active = true;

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
            if (!active) break;
            // redoing moves is not possible after a new move has been done
            redoableMoves.clear();

            // display board after a move is done
            ConsoleDisplay.displayBoard( Board.SQUARES );
            System.out.println( "!" + input.getCurrentInput() );

            // after turn check status (check, checkmate, draw) and remove enpassantesquare if needed
            afterMove( Game.useGUI );
            if (active) ConsoleDisplay.displayTurnMessage();
        }
        if (Game.useClocks) {
            playerOne.getChessClock().stop();
            playerTwo.getChessClock().stop();
        }
        System.out.println(Game.languagePack.getString("gameOver"));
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
        Square start = m.getStartPoint();
        Square end = m.getEndPoint();
        if (start == null || end == null || start != Board.SQUARES[start.getX()][start.getY()]
                || end != Board.SQUARES[end.getX()][end.getY()]) {
            return false;
        }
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

        swapTurn();

        if ( Game.useClocks ) { GUIMatchModel.swapClock(); }
        if ( active && useGUI && !turn.isHuman() ) { turn.makeMove(); }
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
        updateStatus(!turn.isColor());
    }

    private void updateStatus(boolean colorToMove) {
        boolean check = inCheck(colorToMove);
        boolean noMoves = hasNoMoves(colorToMove);
        if (check && noMoves) {
            status = 2;
        } else if (noMoves || isRemi()) {
            status = 3;
        } else {
            status = check ? 1 : 0;
        }
        active = status < 2;
    }

    public void undoLastMove() {
        Move move = history.remove(history.size() - 1);
        move.undo(Board.SQUARES);
        redoableMoves.add(move);
        swapTurn();
        updateStatus(turn.isColor());
    }

    public void redoLastMove() {
        Move move = redoableMoves.remove(redoableMoves.size() - 1);
        moveHandler(move, true);
        swapTurn();
        updateStatus(turn.isColor());
    }

    void updateStatusForTurn() {
        updateStatus(turn.isColor());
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
        return inCheck(!turn.isColor());
    }

    private boolean inCheck(boolean color) {
        Piece king = color ? Board.BLACK_KING : Board.WHITE_KING;
        return king.getSquare().isThreatened(Board.SQUARES, !color, false);
    }

    public boolean isCheckMate() {
        return isCheck() && hasNoMoves(!turn.isColor());
    }

    private boolean hasNoMoves(boolean color) {
        List<Piece> pieces = color ? Board.BLACK_PIECES : Board.WHITE_PIECES;
        for (Piece piece : pieces) {
            if (!piece.getMovableFields(Board.SQUARES).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if the game is a draw.
     *
     * @return true if the game is a draw
     */
    public boolean isRemi()
    {
        int count = Board.WHITE_PIECES.size() + Board.BLACK_PIECES.size();
        if (count == 2) {
            return true;
        }
        return count == 3 && (Board.listContains(true, Bishop.class)
                || Board.listContains(false, Bishop.class) || Board.listContains(true, Knight.class)
                || Board.listContains(false, Knight.class));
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
