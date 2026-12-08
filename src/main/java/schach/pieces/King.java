package schach.pieces;

import schach.game.Square;

/**
 * The king subclass which contains information about the king's behaviour.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class King extends Piece
{

    /**
     * Constructor for King.
     *
     * @param square the square position
     * @param color color of the piece
     */
    public King( Square square, boolean color )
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
        if ( Math.abs(move.getEndPoint().getX() - move.getStartPoint().getX()) <= 1
                && Math.abs(move.getEndPoint().getY() - move.getStartPoint().getY()) <= 1 )
        {
            return true;
        }
        else if ( !super.hasMoved()
                && Math.abs(move.getEndPoint().getX() - move.getStartPoint().getX()) == 2
                && move.getEndPoint().getY() - move.getStartPoint().getY() == 0 )
        {
            return checkRochade();
        }
        else { return false; }
    }

    /**
     * Checks if move is rochade.
     *
     * @return true if move is rochade
     */
    public boolean checkRochade()
    {
        int direction = (move.getEndPoint().getX() - move.getStartPoint().getX()) / 2;

        if ( !squares[direction > 0 ? 7 : 0][move.getStartPoint().getY()].isEmpty()
                && squares[direction > 0 ? 7 : 0][move.getStartPoint().getY()].getPiece().hasMoved() )
            return false;
        if ( !cycleThroughFields() )
            return false;

        move.setType( direction > 0 ? 4 : 3 );
        return true;
    }

    /**
     * Cycles through fields between king and rook and checks if conditions are met.
     * Conditions are:
     * - no square from and between king to rook are threatened
     * - squares between king and rook are empty
     *
     * @return true if conditions are met
     */
    public boolean cycleThroughFields()
    {
        int distance = ( move.getEndPoint().getX() - move.getStartPoint().getX() ) / 2;

        for ( int i = 1; i <= ( distance == 1 ? 2 : 3 ); i++ )
        {
            distance = distance > 0 ? 1 : -1;

            if ( i <= 2 && squares[move.getStartPoint().getX() + distance][move.getStartPoint().getY()]
                    .isThreatened( squares, !move.isPlayerColor(), false) )
                return false;

            if ( !(squares[move.getStartPoint().getX() + distance][move.getStartPoint().getY()].isEmpty()) )
                return false;
        }
        return true;
    }
}
