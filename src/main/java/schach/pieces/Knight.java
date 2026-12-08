package schach.pieces;

import schach.game.Square;

/**
 * The knight subclass which contains information about the knight's behaviour.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class Knight extends Piece
{

    /**
     * Constructor for Knight.
     *
     * @param square the square position
     * @param color color of the piece
     */
    public Knight( Square square, boolean color )
    {
        super( square, color );
    }

    /**
     * Checks if move is valid.
     *
     * @return true if move is valid
     */
    @Override
    public boolean validMove()
    {
        return Math.abs( move.getEndPoint().getX() - move.getStartPoint().getX() ) == 2
                && Math.abs( move.getEndPoint().getY() - move.getStartPoint().getY() ) == 1
                || Math.abs( move.getEndPoint().getX() - move.getStartPoint().getX() ) == 1
                && Math.abs( move.getEndPoint().getY() - move.getStartPoint().getY() ) == 2;
    }
}

