package schach.pieces;

import schach.game.Square;

/**
 * @author Gruppe 18
 * @author joell
 */
public class Rook extends Piece {
    public Rook(Square square, boolean color) {
        super(square, color);
    }

    @Override
    public boolean validMove() {
        int files = Math.abs(move.fileDelta());
        int ranks = Math.abs(move.rankDelta());
        boolean changesOneAxis = (files == 0) != (ranks == 0);
        return changesOneAxis && !isBlocked();
    }
}
