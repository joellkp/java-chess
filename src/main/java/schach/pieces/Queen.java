package schach.pieces;

import schach.game.Square;

/**
 * @author Gruppe 18
 * @author joell
 */
public class Queen extends Piece {
    public Queen(Square square, boolean color) {
        super(square, color);
    }

    @Override
    public boolean validMove() {
        int files = Math.abs(move.fileDelta());
        int ranks = Math.abs(move.rankDelta());
        boolean followsLine = files == 0 || ranks == 0 || files == ranks;
        return (files != 0 || ranks != 0) && followsLine && !isBlocked();
    }
}
