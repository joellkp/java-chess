package schach.pieces;

import schach.game.Move;
import schach.game.Square;

/**
 * @author Gruppe 18
 * @author joell
 */
public class King extends Piece {

    public King(Square square, boolean color) {
        super(square, color);
    }

    @Override
    public boolean validMove() {
        int files = Math.abs(move.fileDelta());
        int ranks = Math.abs(move.rankDelta());
        if (files <= 1 && ranks <= 1) {
            return true;
        }
        return !hasMoved() && files == 2 && ranks == 0 && checkRochade();
    }

    /** Tests castling rights, the rook's path, and the king's starting, crossing and landing squares. */
    public boolean checkRochade() {
        int rank = isColor() ? 7 : 0;
        int direction = Integer.signum(move.fileDelta());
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
        move.setType(direction > 0 ? Move.CASTLE_KINGSIDE : Move.CASTLE_QUEENSIDE);
        return true;
    }
}
