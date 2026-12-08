package schach.game;

import schach.pieces.King;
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
    private Square previousEnPassant;
    private Piece originalPawn;
    private char promotion = 'Q';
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
        this.type = m.type;
        this.promotion = m.promotion;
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
        Move previousMove = Piece.move;
        Square[][] previousBoard = Piece.squares;
        Piece.move = this;
        Piece.squares = squares;
        try {
            type = 0;
            if (startPoint.isEmpty() || startPoint.getPiece().isColor() != playerColor
                    || (!endPoint.isEmpty() && (endPoint.getPiece().isColor() == playerColor
                    || endPoint.getPiece() instanceof King))
                    || !startPoint.getPiece().validMove()) {
                return false;
            }
            if (!useIsCheck) {
                return true;
            }
            simulationBoard.createBoardCopy(squares);
            return !isCheckAfter();
        } finally {
            Piece.move = previousMove;
            Piece.squares = previousBoard;
        }
    }

    /**
     * Simulates the move and checks if it would cause the player's own king to be in check.
     *
     * @return true if the king is in check after
     */
    public boolean isCheckAfter()
    {
        Square[][] copy = simulationBoard.getSquaresCopy();
        onBoard(copy).execute(copy);
        Piece king = Board.getKing(playerColor, copy);
        return king.getSquare().isThreatened(copy, !playerColor, false);
    }

    private Move onBoard(Square[][] board) {
        Move copy = new Move(playerColor, board[startPoint.getX()][startPoint.getY()],
                board[endPoint.getX()][endPoint.getY()]);
        copy.type = type;
        copy.promotion = promotion;
        return copy;
    }

    /**
     * Executes the move according to it's type.
     *
     * @param squares the board where the move gets executed
     */
    public void execute( Square[][] squares )
    {
        toBeBeatenPiece = endPoint.getPiece();
        pieceMovedFirstTime = !startPoint.getPiece().hasMoved();
        if (squares == Board.SQUARES) {
            previousEnPassant = Board.enPassanteSquare;
        }

        if ( type == 3 || type == 4 ) { executeRochade( squares ); }
        else if ( type == 1 ) { executeEnPassante( squares ); }
        else if ( type == 2 ) { executePawnTrans( squares ); }
        if (squares == Board.SQUARES) {
            Board.enPassanteSquare = type == 5
                    ? squares[startPoint.getX()][(startPoint.getY() + endPoint.getY()) / 2] : null;
        }

        // execution of every move: swap the state of the starting point with ending point
        startPoint.getPiece().setSquare( endPoint );
        endPoint.setPiece( startPoint.getPiece() );
        endPoint.setEmpty( false );
        endPoint.getPiece().setMoved(true);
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
        Square captured = squares[endPoint.getX()][startPoint.getY()];
        toBeBeatenPiece = captured.getPiece();
        captured.removePiece();
    }

    /**
     * Executes the move if it is a pawn transformation.
     *
     * @param squares the squares of the board where the move gets executed
     */
    public void executePawnTrans( Square[][] squares )
    {
        originalPawn = startPoint.getPiece();
        Piece piece;
        switch (promotion) {
            case 'R': piece = new Rook(startPoint, playerColor); break;
            case 'B': piece = new Bishop(startPoint, playerColor); break;
            case 'K': piece = new Knight(startPoint, playerColor); break;
            default: piece = new Queen(startPoint, playerColor);
        }
        if (squares == Board.SQUARES) {
            Board.replacePiece(originalPawn, piece);
        }
        startPoint.setPiece(piece);
    }

    public char getPromotion() {
        return promotion;
    }

    public void setPromotion(char promotion) {
        if ("QRBK".indexOf(promotion) < 0) {
            throw new IllegalArgumentException("Invalid promotion piece");
        }
        this.promotion = promotion;
    }

    /**
     * Undoes a move on chosen board squares and sets the status of each piece back as well.
     *
     * @param squares the squares the move is undone
     */
    public void undo( Square[][] squares )
    {
        Piece moved = endPoint.getPiece();
        if (type == 2) {
            if (squares == Board.SQUARES) {
                Board.replacePiece(moved, originalPawn);
            }
            moved = originalPawn;
        }
        endPoint.removePiece();
        moved.setSquare(startPoint);
        moved.setMoved(!pieceMovedFirstTime);
        startPoint.setPiece(moved);
        if (type == 3 || type == 4) {
            Square rookFrom = squares[type == 3 ? 3 : 5][startPoint.getY()];
            Square rookHome = squares[type == 3 ? 0 : 7][startPoint.getY()];
            Piece rook = rookFrom.getPiece();
            rookFrom.removePiece();
            rook.setSquare(rookHome);
            rook.setMoved(false);
            rookHome.setPiece(rook);
        }
        if (toBeBeatenPiece != null) {
            Square restored = type == 1 ? squares[endPoint.getX()][startPoint.getY()] : endPoint;
            restored.setPiece(toBeBeatenPiece);
            if (squares == Board.SQUARES) {
                Board.BEATEN_PIECES.remove(toBeBeatenPiece);
                (toBeBeatenPiece.isColor() ? Board.BLACK_PIECES : Board.WHITE_PIECES).add(toBeBeatenPiece);
            }
        }
        if (squares == Board.SQUARES) {
            Board.enPassanteSquare = previousEnPassant;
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
        int priority = 5;

        if ( endPoint.isThreatened( Board.SQUARES, !playerColor, false ) ) { priority++; }
        if ( !endPoint.isEmpty() )
        {
            if ( priority == 6 && startPoint.getPiece().getValue() < endPoint.getPiece().getValue() ) { priority--; }
            else if ( priority == 6 && startPoint.getPiece().getValue() >= endPoint.getPiece().getValue() ) { priority++; }
            else { priority -= 2; }
        }

        if ( startPoint.isThreatened( Board.SQUARES, !playerColor, false ) ) { priority -= startPoint.getPiece().getValue(); }

        priority += determinePriorityAfterExecution(AI);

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
        simulationBoard.createBoardCopy();
        Square[][] squares = simulationBoard.getSquaresCopy();
        int amountThreatPiecesBefore = AI.getThreatenedNoProtectedPieces(squares).size();

        onBoard(squares).execute(squares);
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


