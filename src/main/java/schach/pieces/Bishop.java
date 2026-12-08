package schach.pieces;

import schach.game.Square;

/**
 * The bishop subclass which contains information about the bishop's behaviour.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class Bishop extends Piece
{

    /**
     * Constructor for Bishop.
     *
     * @param square the square position
     * @param color color of the piece
     */
    public Bishop( Square square, boolean color )
    {
        super( square, color );
    }

    /**
     * Checks if move is valid.
     *
     * @return start checkForBlocks() if valid, else return false
     */
    @Override
    public boolean validMove()
    {
        if ( Math.abs(move.getEndPoint().getX() - move.getStartPoint().getX()) == Math.abs(move.getEndPoint().getY() - move.getStartPoint().getY()) ) {
            return !super.isBlocked();
        }
        return false;
    }
}
