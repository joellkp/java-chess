package schach.pieces;

import schach.game.Square;

/**
 * @author Gruppe 18
 * @author joell
 */
public class Bishop extends Piece {
    public Bishop(Square square, boolean color) {
        super(square, color);
    }

    @Override
    public boolean validMove() {
        int files = Math.abs(move.fileDelta());
        int ranks = Math.abs(move.rankDelta());
        return files > 0 && files == ranks && !isBlocked();
    }
}
