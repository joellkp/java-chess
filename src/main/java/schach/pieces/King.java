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
        int rank = isColor() ? 7 : 0;
        int direction = Integer.signum(move.getEndPoint().getX() - move.getStartPoint().getX());
        if (move.getStartPoint().getX() != 4 || move.getStartPoint().getY() != rank) {
            return false;
        }
        int rookFile = direction > 0 ? 7 : 0;
        Piece rook = squares[rookFile][rank].getPiece();
        if (!(rook instanceof Rook) || rook.isColor() != isColor() || rook.hasMoved()) {
            return false;
        }
        for (int file = 4 + direction; file != rookFile; file += direction) {
            if (!squares[file][rank].isEmpty()) {
                return false;
            }
        }
        for (int step = 0; step <= 2; step++) {
            if (squares[4 + step * direction][rank].isThreatened(squares, !isColor(), false)) {
                return false;
            }
        }
        move.setType(direction > 0 ? 4 : 3);
        return true;
    }
}
