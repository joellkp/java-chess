package schach.game;

import schach.pieces.Pawn;
import schach.pieces.Piece;
import schach.pieces.Rook;
import schach.pieces.Queen;
import schach.pieces.Bishop;
import schach.pieces.Knight;

import java.util.ArrayList;
import java.util.List;

/**
 * The move class which verifies and checks player's moves and executes them.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class Move
{

    public Board simulationBoard = new Board();
    public static Square enPassanteSquareSimulation;
    private final boolean playerColor;
    private final Square startPoint;
    private final Square endPoint;
    private Piece toBeBeatenPiece = null;
    private boolean pieceMovedFirstTime = false;
    private int type = 0; // 0 = normal move, 1 = en passante, 2 = pawn transform, 3 = big rochade, 4 = small rochade, 5 = pawn moved two

    /**
     * Constructor for a move.
     *
     * @param playerColor the color of the player who makes the move
     * @param startPoint the starting point square
     * @param endPoint the ending point square
     */
    public Move( boolean playerColor, Square startPoint, Square endPoint )
    {
        this.playerColor = playerColor;
        this.startPoint = startPoint;
        this.endPoint = endPoint;
    }

    /**
     * Constructor to create a copy of a move.
     *
     * @param m the move which is copied
     */
    public Move( Move m )
    {
        this.playerColor = m.playerColor;
        this.startPoint = new Square( m.startPoint.getX(), m.startPoint.getY() );
        this.startPoint.setPiece( m.startPoint.getPiece().createCopy(this.startPoint, m.startPoint.getPiece().isColor()) );
        this.endPoint = new Square( m.endPoint.getX(), m.endPoint.getY() );
        if ( !m.endPoint.isEmpty() )
            this.endPoint.setPiece(m.endPoint.getPiece().createCopy( this.endPoint, m.endPoint.getPiece().isColor()) );
    }

    /**
     * Checks if a move is allowed.
     *
     * @param squares the board where the move is getting checked
     * @param useIsCheck true if move wants to be checked if the king is in check after execution
     * @return true if move is allowed
     */
    public boolean isAllowed( Square[][] squares, boolean useIsCheck )
    {
        Piece.move = this;
        Square[][] sq = squares;
        Square[][] oSquares = Piece.squares;
        Piece.squares = sq;
        try
        {
            if ( !startPoint.isEmpty()
                    && startPoint.getPiece().isColor() == playerColor
                    && (!endPoint.isEmpty() && endPoint.getPiece().isColor() != playerColor) ^ endPoint.isEmpty()
                    && startPoint.getPiece().validMove() )
            {
                if ( useIsCheck ) { simulationBoard.createBoardCopy(); }
                return !useIsCheck || !isCheckAfter();
            }
            else { return false; }
        }
        catch (Throwable ignored) { return false; }
        finally
        {
            Piece.squares = oSquares;
            toBeBeatenPiece = null;
        }
    }

    /**
     * Simulates the move and checks if it would cause the player's own king to be in check.
     *
     * @return true if the king is in check after
     */
    public boolean isCheckAfter()
    {
        // create a copy of the Move
        Move m = new Move( this );

        // overwrite squares of the copied board with the start and endpoint of the copied move
        simulationBoard.getSquaresCopy()[m.startPoint.getX()][m.startPoint.getY()] = m.startPoint;
        simulationBoard.getSquaresCopy()[m.endPoint.getX()][m.endPoint.getY()] = m.endPoint;

        // execute the copied move on the copied board
        m.execute( simulationBoard.getSquaresCopy() );

        // check and return if the player's king is threatened after
        Piece king = Board.getKing( playerColor, simulationBoard.getSquaresCopy() );
        List<Piece> opponentPieces = new ArrayList<>();
        Board.addPieces( simulationBoard.getSquaresCopy(), opponentPieces, !playerColor );
        
        return simulationBoard.getSquaresCopy()[king.getSquare().getX()][king.getSquare().getY()]
                .isThreatened( simulationBoard.getSquaresCopy(), opponentPieces, false );
    }

    /**
     * Executes the move according to it's type.
     *
     * @param squares the board where the move gets executed
     */
    public void execute( Square[][] squares )
    {
        if ( !endPoint.isEmpty() ) { toBeBeatenPiece = endPoint.getPiece(); }

        if ( type == 3 || type == 4 ) { executeRochade( squares ); }
        else if ( type == 1 ) { executeEnPassante( squares ); }
        else if ( type == 2 ) { executePawnTrans( squares ); }
        else if ( type == 5 ) { Board.enPassanteSquare = new Square( startPoint.getX(), startPoint.getY() + (startPoint.getPiece().isColor() ? -1 : +1 ) ); }

        // execution of every move: swap the state of the starting point with ending point
        startPoint.getPiece().setSquare( endPoint );
        endPoint.setPiece( startPoint.getPiece() );
        endPoint.setEmpty( false );
        if ( !endPoint.getPiece().hasMoved() )
        {
            pieceMovedFirstTime = true;
            endPoint.getPiece().setMoved( true );
        }
        startPoint.removePiece();
    }

    /**
     * Executes the move if it is a rochade.
     *
     * @param squares the board where the move gets executed
     */
    public void executeRochade( Square[][] squares )
    {
        Square rookStartPoint = squares[type == 3 ? 0 : 7][startPoint.getY()];
        Square rookEndPoint = squares[startPoint.getX() + ( type == 3 ? -1 : 1 )][startPoint.getY()];

        new Move( playerColor, rookStartPoint, rookEndPoint ).execute( squares );
    }

    /**
     * Executes the move if it is an en passante.
     *
     * @param squares the board where the move gets executed
     */
    public void executeEnPassante( Square[][] squares )
    {
        toBeBeatenPiece = squares[Board.enPassanteSquare.getX()][Board.enPassanteSquare.getY() + (!playerColor? -1 : +1)].getPiece();
        squares[Board.enPassanteSquare.getX()][Board.enPassanteSquare.getY() + (!playerColor? -1 : +1)]
                .removePiece();
    }

    /**
     * Executes the move if it is a pawn transformation.
     *
     * @param squares the squares of the board where the move gets executed
     */
    public void executePawnTrans( Square[][] squares )
    {
        Piece piece = startPoint.getPiece();
        String input = Game.currentMatch.getInput().getCurrentInput();
        if ( !Game.useGUI )
        {
            if ( input.length() == 5 ) { piece = new Queen( startPoint, playerColor ); }
            else
            {
                switch( input.charAt(5) )
                {
                    case 'Q':
                        piece = new Queen( startPoint, playerColor );
                        break;
                    case 'R':
                        piece = new Rook( startPoint, playerColor );
                        break;
                    case 'K':
                        piece = new Knight( startPoint, playerColor );
                        break;
                    case 'B':
                        piece = new Bishop( startPoint, playerColor );
                        break;
                }
            }
        }
        else { piece = new Queen( startPoint, playerColor ); }

        if ( Board.SQUARES == squares ) { Board.replacePiece( startPoint.getPiece(), piece ); }

        startPoint.setPiece( piece );
    }

    /**
     * Undoes a move on chosen board squares and sets the status of each piece back as well.
     *
     * @param squares the squares the move is undone
     */
    public void undo( Square[][] squares )
    {
        if ( type > 0 ) { undoForType( squares ); }

        // creating a new Move but swap endPoint and startPoint and executes the move
        new Move( playerColor, endPoint, startPoint ).execute( squares );
        // if the piece moved for the first time in this move, undo setMoved
        if ( pieceMovedFirstTime ) { startPoint.getPiece().setMoved( false ); }

        // if another piece was beaten by this move, undo the beating process
        if ( toBeBeatenPiece != null )
        {
            endPoint.setPiece( toBeBeatenPiece );
            // if squares are the Board squares, undo the list placings
            if ( Board.SQUARES == squares )
            {
                Board.BEATEN_PIECES.remove( toBeBeatenPiece );

                if ( toBeBeatenPiece.isColor() ) { Board.BLACK_PIECES.add( toBeBeatenPiece ); }
                else { Board.WHITE_PIECES.add( toBeBeatenPiece ); }
            }
        }
    }

    /**
     * Undo method to undo move for a certain type
     *
     * @param squares the squares the move is undone
     */
    public void undoForType( Square[][] squares )
    {
        // Need to do certain steps corresponding to the type of the move
        switch ( type )
        {
            case 1:
                squares[Board.enPassanteSquare.getX()][Board.enPassanteSquare.getY() + (!playerColor? -1 : +1)]
                        .setPiece( toBeBeatenPiece );
                break;
            case 2:
                Piece pawn = new Pawn( endPoint, playerColor );
                endPoint.setPiece( pawn );
                break;
            case 3:
                new Move( playerColor, squares[3][startPoint.getY()], squares[0][startPoint.getY()] ).execute( squares );
                break;
            case 4:
                new Move( playerColor, squares[5][startPoint.getY()], squares[7][startPoint.getY()] ).execute( squares );
                break;
        }
    }

    /**
     * Determines the priority of a move for the AI.
     *
     * @param AI the player object of the AI
     * @return int the priority value
     */
    public int getPriority( Player AI )
    {
        simulationBoard.createBoardCopy();
        Move m = new Move( this );
        int priority = 5;

        if ( endPoint.isThreatened( Board.SQUARES, !playerColor, false ) ) { priority++; }
        if ( !endPoint.isEmpty() )
        {
            if ( priority == 6 && startPoint.getPiece().getValue() < endPoint.getPiece().getValue() ) { priority--; }
            else if ( priority == 6 && startPoint.getPiece().getValue() >= endPoint.getPiece().getValue() ) { priority++; }
            else { priority -= 2; }
        }

        if ( startPoint.isThreatened( Board.SQUARES, !playerColor, false ) ) { priority -= startPoint.getPiece().getValue(); }

        priority += m.determinePriorityAfterExecution(AI);

        return priority;
    }

    /**
     * Determines the priority of a move for the AI after it's execution.
     *
     * @param AI the player object of the AI
     * @return int the priority value
     */
    public int determinePriorityAfterExecution( Player AI )
    {
        int priority = 9;
        Move m = new Move( this );
        simulationBoard.createBoardCopy();
        Square[][] squares = simulationBoard.getSquaresCopy();
        int amountThreatPiecesBefore = AI.getThreatenedNoProtectedPieces(squares).size();

        m.execute(squares);
        int amountThreatPiecesAfter = AI.getThreatenedNoProtectedPieces(squares).size();

        if ( amountThreatPiecesBefore > amountThreatPiecesAfter ) { priority--; }
        else if ( amountThreatPiecesBefore < amountThreatPiecesAfter ) { priority++; }

        List<Piece> playerPieces = new ArrayList<>();
        Board.addPieces(squares, playerPieces, playerColor);

        if ( Board.getKing( !playerColor, squares ).getSquare().isThreatened( squares, playerPieces, true ) ) { priority -= 4; }
        else
        {
            for ( Square sq : Board.getKing(!playerColor, squares).getMovableFields(squares) )
            {
                if ( sq.isThreatened(squares, playerPieces, true) ) { priority--; }
            }
        }
        return priority;
    }

    /**
     * Adds a beaten piece to the beatenPiece list and removes the piece from the according pieces list.
     *
     * @param piece The beaten piece
     */
    public void beatenPiece( Piece piece )
    {
        Board.BEATEN_PIECES.add(piece);

        if ( playerColor ) { Board.WHITE_PIECES.remove(piece); }
        else { Board.BLACK_PIECES.remove(piece); }
    }

    /**
     * Getter method for the player's color (white is false, black is true).
     *
     * @return true if the playercolor is black
     */
    public boolean isPlayerColor()
    {
        return playerColor;
    }

    /**
     * Getter method for the starting point square.
     *
     * @return Square the starting point square
     */
    public Square getStartPoint()
    {
        return startPoint;
    }

    /**
     * Getter method for the ending point square.
     *
     * @return Square the ending point square
     */
    public Square getEndPoint()
    {
        return endPoint;
    }

    /**
     * Setter method for the move's type. (0 = normal move, 1 = en passante, 2 = pawn transform, 3 = big rochade, 4 = small rochade, 5 = pawn moved two)
     *
     * @param type The move's type
     */
    public void setType( int type )
    {
        this.type = type;
    }

    /**
     * Getter method for the move's type.
     *
     * @return The move's type
     */
    public int getType()
    {
        return type;
    }

    /**
     * Getter method for the piece that would become beaten after the move.
     *
     * @return Piece The piece which is to be beaten
     */
    public Piece getToBeBeatenPiece()
    {
        return toBeBeatenPiece;
    }
}


