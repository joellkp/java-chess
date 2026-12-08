package schach.pieces;

import schach.game.Square;

/**
 * The queen subclass which contains information about the queen's behaviour.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class Queen extends Piece {

    /**
     * Constructor for Queen.
     *
     * @param square the square position
     * @param color color of the piece
     */
    public Queen( Square square, boolean color )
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
        if ( (move.getEndPoint().getX() - move.getStartPoint().getX()) == 0
                ^ (move.getEndPoint().getY() - move.getStartPoint().getY() == 0)
                ^ (Math.abs( move.getEndPoint().getX() - move.getStartPoint().getX() )
                == Math.abs( move.getEndPoint().getY() - move.getStartPoint().getY() )) )
        {
            return !super.isBlocked();
        }
        return false;
    }
}