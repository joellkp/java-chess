package schach.pieces;

import schach.game.Square;

/**
 * @author Gruppe 18
 * @author joell
 */
public class Knight extends Piece {
    public Knight(Square square, boolean color) {
        super(square, color);
    }

    @Override
    public boolean validMove() {
        int files = Math.abs(move.fileDelta());
        int ranks = Math.abs(move.rankDelta());
        return (files == 2 && ranks == 1) || (files == 1 && ranks == 2);
    }
}
