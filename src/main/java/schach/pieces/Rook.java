package schach.pieces;

import schach.game.Square;

/**
 * The rook subclass which contains information about the rook's behaviour.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class Rook extends Piece {

    /**
     * Constructor for Rook.
     *
     * @param square the square position
     * @param color color of the piece
     */
    public Rook( Square square, boolean color )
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
        if ( Math.abs(move.getEndPoint().getX() - move.getStartPoint().getX()) == 0
                ^ Math.abs(move.getEndPoint().getY() - move.getStartPoint().getY()) == 0 )
        {
            return !super.isBlocked();
        }
        return false;
    }
}