package schach.game;

import java.util.ArrayList;
import java.util.List;
import schach.pieces.Bishop;
import schach.pieces.King;
import schach.pieces.Knight;
import schach.pieces.Piece;
import schach.pieces.Queen;
import schach.pieces.Rook;

/**
 * Validates, applies and reverses one move on a live or simulated board.
 *
 * @author Gruppe 18
 * @author joell
 */
public class Move {

    public static final int NORMAL = 0;
    public static final int EN_PASSANT = 1;
    public static final int PROMOTION = 2;
    public static final int CASTLE_QUEENSIDE = 3;
    public static final int CASTLE_KINGSIDE = 4;
    public static final int DOUBLE_PAWN_PUSH = 5;

    private static final int BASE_MOVE_SCORE = 5;
    private static final int BASE_POSITION_SCORE = 9;
    private static final int UNDEFENDED_CAPTURE_BONUS = 2;
    private static final int CHECK_BONUS = 4;

    public final Board simulationBoard = new Board();
    private Square previousEnPassant;
    private Piece originalPawn;
    private char promotion = 'Q';
    private final boolean playerColor;
    private final Square startPoint;
    private final Square endPoint;
    private Piece capturedPiece;
    private boolean firstMoveForPiece;
    private int type = NORMAL;

    public Move(boolean playerColor, Square startPoint, Square endPoint) {
        this.playerColor = playerColor;
        this.startPoint = startPoint;
        this.endPoint = endPoint;
    }

    public Move(Move source) {
        playerColor = source.playerColor;
        type = source.type;
        promotion = source.promotion;
        startPoint = new Square(source.startPoint.getX(), source.startPoint.getY());
        Piece moving = source.startPoint.getPiece();
        startPoint.setPiece(moving.createCopy(startPoint, moving.isColor()));
        endPoint = new Square(source.endPoint.getX(), source.endPoint.getY());
        if (!source.endPoint.isEmpty()) {
            Piece target = source.endPoint.getPiece();
            endPoint.setPiece(target.createCopy(endPoint, target.isColor()));
        }
    }

    public int fileDelta() {
        return endPoint.getX() - startPoint.getX();
    }

    public int rankDelta() {
        return endPoint.getY() - startPoint.getY();
    }

    /** Optionally simulate the move to rule out exposing the moving player's king. */
    public boolean isAllowed(Square[][] squares, boolean checkKingSafety) {
        Move previousMove = Piece.move;
        Square[][] previousBoard = Piece.squares;
        Piece.move = this;
        Piece.squares = squares;
        try {
            type = NORMAL;
            Piece movingPiece = startPoint.getPiece();
            if (startPoint.isEmpty() || movingPiece.isColor() != playerColor) {
                return false;
            }
            Piece target = endPoint.getPiece();
            if (!endPoint.isEmpty() && (target.isColor() == playerColor || target instanceof King)) {
                return false;
            }
            if (!movingPiece.validMove()) {
                return false;
            }
            if (!checkKingSafety) {
                return true;
            }
            simulationBoard.createBoardCopy(squares);
            return !isCheckAfter();
        } finally {
            Piece.move = previousMove;
            Piece.squares = previousBoard;
        }
    }

    /** The simulation includes captures, castling and promotion before the king is checked. */
    public boolean isCheckAfter() {
        Square[][] copy = simulationBoard.getSquaresCopy();
        onBoard(copy).execute(copy);
        Piece king = Board.getKing(playerColor, copy);
        return king.getSquare().isThreatened(copy, !playerColor, false);
    }

    private Move onBoard(Square[][] board) {
        Move copy = new Move(
                playerColor, board[startPoint.getX()][startPoint.getY()], board[endPoint.getX()][endPoint.getY()]);
        copy.type = type;
        copy.promotion = promotion;
        return copy;
    }

    /** Records capture and first-move state so that undo can restore the position. */
    public void execute(Square[][] squares) {
        capturedPiece = endPoint.getPiece();
        firstMoveForPiece = !startPoint.getPiece().hasMoved();
        if (squares == Board.SQUARES) {
            previousEnPassant = Board.enPassanteSquare;
        }

        switch (type) {
            case CASTLE_QUEENSIDE:
            case CASTLE_KINGSIDE:
                executeRochade(squares);
                break;
            case EN_PASSANT:
                executeEnPassante(squares);
                break;
            case PROMOTION:
                executePawnTrans(squares);
                break;
            default:
                break;
        }
        if (squares == Board.SQUARES) {
            Board.enPassanteSquare = type == DOUBLE_PAWN_PUSH
                    ? squares[startPoint.getX()][(startPoint.getY() + endPoint.getY()) / 2]
                    : null;
        }

        Piece movedPiece = startPoint.getPiece();
        movedPiece.setSquare(endPoint);
        movedPiece.setMoved(true);
        endPoint.setPiece(movedPiece);
        startPoint.removePiece();
    }

    /** Moves the rook while the king is still on its starting square. */
    public void executeRochade(Square[][] squares) {
        Square rookStartPoint = squares[type == CASTLE_QUEENSIDE ? 0 : 7][startPoint.getY()];
        Square rookEndPoint = squares[startPoint.getX() + (type == CASTLE_QUEENSIDE ? -1 : 1)][startPoint.getY()];

        new Move(playerColor, rookStartPoint, rookEndPoint).execute(squares);
    }

    public void executeEnPassante(Square[][] squares) {
        Square captured = squares[endPoint.getX()][startPoint.getY()];
        capturedPiece = captured.getPiece();
        captured.removePiece();
    }

    public void executePawnTrans(Square[][] squares) {
        originalPawn = startPoint.getPiece();
        Piece piece;
        switch (promotion) {
            case 'R':
                piece = new Rook(startPoint, playerColor);
                break;
            case 'B':
                piece = new Bishop(startPoint, playerColor);
                break;
            case 'K':
                piece = new Knight(startPoint, playerColor);
                break;
            default:
                piece = new Queen(startPoint, playerColor);
        }
        if (squares == Board.SQUARES) {
            Board.replacePiece(originalPawn, piece);
        }
        startPoint.setPiece(piece);
    }

    public char getPromotion() {
        return promotion;
    }

    public void setPromotion(char promotion) {
        if ("QRBK".indexOf(promotion) < 0) {
            throw new IllegalArgumentException("Invalid promotion piece");
        }
        this.promotion = promotion;
    }

    /** Restores captured pieces, castling rights and the previous en passant target. */
    public void undo(Square[][] squares) {
        Piece moved = endPoint.getPiece();
        if (type == PROMOTION) {
            if (squares == Board.SQUARES) {
                Board.replacePiece(moved, originalPawn);
            }
            moved = originalPawn;
        }
        endPoint.removePiece();
        moved.setSquare(startPoint);
        moved.setMoved(!firstMoveForPiece);
        startPoint.setPiece(moved);
        if (type == CASTLE_QUEENSIDE || type == CASTLE_KINGSIDE) {
            Square rookFrom = squares[type == CASTLE_QUEENSIDE ? 3 : 5][startPoint.getY()];
            Square rookHome = squares[type == CASTLE_QUEENSIDE ? 0 : 7][startPoint.getY()];
            Piece rook = rookFrom.getPiece();
            rookFrom.removePiece();
            rook.setSquare(rookHome);
            rook.setMoved(false);
            rookHome.setPiece(rook);
        }
        if (capturedPiece != null) {
            Square restored = type == EN_PASSANT ? squares[endPoint.getX()][startPoint.getY()] : endPoint;
            restored.setPiece(capturedPiece);
            if (squares == Board.SQUARES) {
                Board.BEATEN_PIECES.remove(capturedPiece);
                (capturedPiece.isColor() ? Board.BLACK_PIECES : Board.WHITE_PIECES).add(capturedPiece);
            }
        }
        if (squares == Board.SQUARES) {
            Board.enPassanteSquare = previousEnPassant;
        }
    }

    /** Lower scores are preferred by the computer player. */
    public int getPriority(Player player) {
        int priority = BASE_MOVE_SCORE;
        boolean targetIsAttacked = endPoint.isThreatened(Board.SQUARES, !playerColor, false);
        if (targetIsAttacked) {
            priority++;
        }
        if (!endPoint.isEmpty()) {
            if (targetIsAttacked) {
                boolean gainsMaterial =
                        startPoint.getPiece().getValue() < endPoint.getPiece().getValue();
                priority += gainsMaterial ? -1 : 1;
            } else {
                priority -= UNDEFENDED_CAPTURE_BONUS;
            }
        }
        if (startPoint.isThreatened(Board.SQUARES, !playerColor, false)) {
            priority -= startPoint.getPiece().getValue();
        }
        return priority + determinePriorityAfterExecution(player);
    }

    public int determinePriorityAfterExecution(Player player) {
        simulationBoard.createBoardCopy();
        Square[][] board = simulationBoard.getSquaresCopy();
        int threatenedBefore = player.getThreatenedNoProtectedPieces(board).size();
        onBoard(board).execute(board);
        int threatenedAfter = player.getThreatenedNoProtectedPieces(board).size();

        int priority = BASE_POSITION_SCORE + Integer.compare(threatenedAfter, threatenedBefore);
        List<Piece> attackingPieces = new ArrayList<>();
        Board.addPieces(board, attackingPieces, playerColor);
        Piece opposingKing = Board.getKing(!playerColor, board);
        if (opposingKing.getSquare().isThreatened(board, attackingPieces, true)) {
            return priority - CHECK_BONUS;
        }
        for (Square escape : opposingKing.getMovableFields(board)) {
            if (escape.isThreatened(board, attackingPieces, true)) {
                priority--;
            }
        }
        return priority;
    }

    public void beatenPiece(Piece piece) {
        Board.BEATEN_PIECES.add(piece);

        if (playerColor) {
            Board.WHITE_PIECES.remove(piece);
        } else {
            Board.BLACK_PIECES.remove(piece);
        }
    }

    public boolean isPlayerColor() {
        return playerColor;
    }

    public Square getStartPoint() {
        return startPoint;
    }

    public Square getEndPoint() {
        return endPoint;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }

    public Piece getToBeBeatenPiece() {
        return capturedPiece;
    }
}
