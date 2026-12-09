package schach.pieces;

import schach.game.Board;
import schach.game.Move;
import schach.game.Square;

/**
 * @author Gruppe 18
 * @author joell
 */
public class Pawn extends Piece {
    private static final int WHITE_FORWARD = 1;
    private static final int BLACK_FORWARD = -1;

    public Pawn(Square square, boolean color) {
        super(square, color);
    }

    @Override
    public boolean validMove() {
        return isColor() ? isValidBlack() : isValidWhite();
    }

    public boolean isValidWhite() {
        return isValidInDirection(WHITE_FORWARD);
    }

    public boolean hasNotMovedWhite() {
        return !hasMoved() && (canAdvanceOneSquare(WHITE_FORWARD) || canAdvanceTwoSquares(WHITE_FORWARD));
    }

    public boolean moveForwardWhite() {
        return hasMoved() && canAdvanceOneSquare(WHITE_FORWARD);
    }

    public boolean moveDiagonalWhite() {
        return canCaptureDiagonally(WHITE_FORWARD);
    }

    public boolean enPassanteWhite() {
        return canCaptureEnPassant(WHITE_FORWARD);
    }

    public boolean isValidBlack() {
        return isValidInDirection(BLACK_FORWARD);
    }

    public boolean hasNotMovedBlack() {
        return !hasMoved() && (canAdvanceOneSquare(BLACK_FORWARD) || canAdvanceTwoSquares(BLACK_FORWARD));
    }

    public boolean moveForwardBlack() {
        return hasMoved() && canAdvanceOneSquare(BLACK_FORWARD);
    }

    public boolean moveDiagonalBlack() {
        return canCaptureDiagonally(BLACK_FORWARD);
    }

    public boolean enPassanteBlack() {
        return canCaptureEnPassant(BLACK_FORWARD);
    }

    private boolean isValidInDirection(int step) {
        int promotionRank = step == WHITE_FORWARD ? 7 : 0;
        if (move.getEndPoint().getY() == promotionRank) {
            move.setType(Move.PROMOTION);
        }
        return canAdvanceOneSquare(step)
                || canAdvanceTwoSquares(step)
                || canCaptureDiagonally(step)
                || canCaptureEnPassant(step);
    }

    private boolean canAdvanceOneSquare(int step) {
        return move.fileDelta() == 0
                && move.rankDelta() == step
                && move.getEndPoint().isEmpty();
    }

    private boolean canAdvanceTwoSquares(int step) {
        Square start = move.getStartPoint();
        int startingRank = step == WHITE_FORWARD ? 1 : 6;
        if (hasMoved()
                || start.getY() != startingRank
                || move.fileDelta() != 0
                || move.rankDelta() != 2 * step
                || !squares[start.getX()][startingRank + step].isEmpty()
                || !move.getEndPoint().isEmpty()) {
            return false;
        }
        move.setType(Move.DOUBLE_PAWN_PUSH);
        return true;
    }

    private boolean canCaptureDiagonally(int step) {
        Square target = move.getEndPoint();
        return Math.abs(move.fileDelta()) == 1
                && move.rankDelta() == step
                && !target.isEmpty()
                && move.getStartPoint().getPiece().isColor()
                        != target.getPiece().isColor();
    }

    private boolean canCaptureEnPassant(int step) {
        Square start = move.getStartPoint();
        Square end = move.getEndPoint();
        if (!end.isEmpty()
                || Board.enPassanteSquare == null
                || start.getY() != (step == WHITE_FORWARD ? 4 : 3)
                || move.rankDelta() != step
                || Math.abs(move.fileDelta()) != 1
                || end.getX() != Board.enPassanteSquare.getX()
                || end.getY() != Board.enPassanteSquare.getY()) {
            return false;
        }
        Piece captured = squares[end.getX()][start.getY()].getPiece();
        if (!(captured instanceof Pawn) || captured.isColor() == isColor()) {
            return false;
        }
        move.setType(Move.EN_PASSANT);
        return true;
    }
}
