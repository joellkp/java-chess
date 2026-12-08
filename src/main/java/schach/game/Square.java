package schach.game;

import schach.pieces.Pawn;
import schach.pieces.King;
import schach.pieces.Piece;

import java.util.List;

/**
 * The class for a square which holds information about the position, piece and state of threat.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
@SuppressWarnings("PMD.DataClass")
public class Square
{

    private final int x;
    private final int y;
    private boolean empty = true;
    private Piece piece;
    private boolean color = false;

    /**
     * Standart constructor for a square
     *
     * @param x the x position of the square
     * @param y the y position of the square
     */
    public Square( int x, int y )
    {
        this.x = x;
        this.y = y;
    }

    /**
     * Standart constructor for a square
     *
     * @param x the x position of the square
     * @param y the y position of the square
     * @param color the color of the square
     */
    public Square( int x, int y, boolean color )
    {
        this.x = x;
        this.y = y;
        this.color = color;
    }

    /**
     * Constructor for Square with positions and pieces.
     *
     * @param x the x position of the square
     * @param y the y position of the square
     * @param piece the piece of the square
     */
    public Square( int x, int y, Piece piece )
    {
        this.x = x;
        this.y = y;
        this.empty = false;
        this.piece = piece;
    }

    /**
     * Constructor to create a copy of a square.
     *
     * @param square the square which is copied
     */
    public Square( Square square )
    {
        this.x = square.x;
        this.y = square.y;
        this.empty = square.empty;
        this.piece = square.empty ? null : square.piece.createCopy( this, square.piece.isColor() );
        this.color = square.color;
    }

    /**
     * Checks if square is threatened by a player (color)
     *
     * @param squares the board where the square is checked
     * @param colorOfThreat color of threatening player
     * @param useIsCheck true if tested moves shall be checked for check after it's execution
     * @return true if piece is threatened
     */
    public boolean isThreatened( Square[][] squares, boolean colorOfThreat, boolean useIsCheck )
    {
        for (Square[] file : squares) {
            for (Square source : file) {
                Piece piece = source.getPiece();
                if (piece != null && piece.isColor() == colorOfThreat && attacks(squares, piece)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Attack maps also include pinned pieces and defended friendly squares. */
    public boolean isThreatened(Square[][] squares, List<Piece> pieces, boolean useIsCheck) {
        for (Piece piece : pieces) {
            if (attacks(squares, piece)) {
                return true;
            }
        }
        return false;
    }

    private boolean attacks(Square[][] board, Piece piece) {
        Square source = piece.getSquare();
        int dx = Math.abs(x - source.x);
        int dy = y - source.y;
        if (dx == 0 && dy == 0) {
            return false;
        }
        if (piece instanceof Pawn) {
            return dx == 1 && dy == (piece.isColor() ? -1 : 1);
        }
        if (piece instanceof King) {
            return dx <= 1 && Math.abs(dy) <= 1;
        }
        Move previousMove = Piece.move;
        Square[][] previousBoard = Piece.squares;
        try {
            Piece.move = new Move(piece.isColor(), source, this);
            Piece.squares = board;
            return piece.validMove();
        } finally {
            Piece.move = previousMove;
            Piece.squares = previousBoard;
        }
    }

    /**
     * Removes a piece from the board.
     */
    public void removePiece()
    {
        empty = true;
        piece = null;
    }

    /**
     * Getter for the x position of the square.
     *
     * @return the x position
     */
    public int getX()
    {
        return x;
    }

    /**
     * Getter for the y position of the square.
     *
     * @return the y position
     */
    public int getY()
    {
        return y;
    }

    /**
     * Checks if square is empty.
     *
     * @return empty if square is empty
     */
    public boolean isEmpty()
    {
        return empty;
    }

    /**
     * Setter for empty.
     *
     * @param empty true if square is empty
     */
    public void setEmpty( boolean empty )
    {
        this.empty = empty;
    }

    /**
     * Getter for piece.
     *
     * @return piece
     */
    public Piece getPiece()
    {
        return piece;
    }

    /**
     * Setter for piece.
     *
     * @param piece Access to piece.
     */
    public void setPiece( Piece piece )
    {
        this.empty = false;
        this.piece = piece;
    }

    /**
     * Getter method for the color of the square.
     *
     * @return true if square is white
     */
    public boolean isColor()
    {
        return color;
    }

    /**
     * Setter method for the color of the square.
     *
     * @param color set true for color white
     */
    public void setColor( boolean color )
    {
        this.color = color;
    }
}
