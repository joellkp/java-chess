package schach.game;

import schach.pieces.Pawn;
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
        List<Piece> checkPieces = !colorOfThreat ? Board.WHITE_PIECES : Board.BLACK_PIECES;
        Square checkedSquare = new Square(this);
        if ( checkedSquare.isEmpty() || checkedSquare.getPiece().isColor() == colorOfThreat )
        {
            checkedSquare.setPiece( new Pawn( checkedSquare, !colorOfThreat ) );
        }
        Move oMove = Piece.move;
        try
        {
            for ( Piece p : checkPieces )
            {
                Square threat = new Square( p.getSquare().getX(), p.getSquare().getY() );
                threat.setPiece( p );
                if ( new Move( colorOfThreat, threat, checkedSquare ).isAllowed(squares, useIsCheck) )
                    return true;
            }
            return false;
        }
        catch (Throwable ignored) { return false; }
        finally { Piece.move = oMove; }
    }

    /**
     * Checks if square is threatened by a list of pieces
     *
     * @param squares the board where the square is checked
     * @param pieces checking pieces
     * @param useIsCheck true if tested moves shall be checked for check after it's execution
     * @return true if piece is threatened
     */
    public boolean isThreatened( Square[][] squares, List<Piece> pieces, boolean useIsCheck )
    {
        Move oMove = Piece.move;
        Square checkedSquare = new Square(this);
        if ( checkedSquare.isEmpty() )
            checkedSquare.setPiece(new Pawn(checkedSquare, false));

        try
        {
            for ( Piece p : pieces )
            {
                checkedSquare.setColor( !p.isColor() );
                Square threat = new Square( p.getSquare().getX(), p.getSquare().getY() );
                threat.setPiece(p);
                if ( new Move( p.isColor(), threat, checkedSquare ).isAllowed( squares, useIsCheck ))
                    return true;
            }
            return false;
        }
        catch (Throwable ignored) { return false; }
        finally { Piece.move = oMove; }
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
