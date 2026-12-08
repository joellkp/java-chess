package schach.pieces;

import schach.game.Move;
import schach.game.Square;

import java.util.ArrayList;
import java.util.List;

/**
 * Movement rules and board state shared by all six piece types.
 *
 * @author Gruppe 18
 * @author joell
 */
public abstract class Piece {

    private Square square;
    private boolean color = false; // false = white, true = black
    private boolean moved = false;
    public static Move move;
    public static Square[][] squares;

    /**
     * Default constructor of a piece.
     */
    public Piece() { }

    public Piece(Square square, boolean color) {
        this.square = square;
        this.color = color;
    }

    /**
     * Abstract method for the validation method for each sub class. Needs to be overwritten with each piece's
     * conditions of a valid move.
     *
     * @return true if move is valid
     */
    public abstract boolean validMove();

    /** Sliding pieces call this after checking the direction of travel. */
    public boolean isBlocked() {
        Square start = move.getStartPoint();
        int fileStep = Integer.signum(move.fileDelta());
        int rankStep = Integer.signum(move.rankDelta());
        int distance = Math.max(Math.abs(move.fileDelta()), Math.abs(move.rankDelta()));
        for (int step = 1; step < distance; step++) {
            if (!squares[start.getX() + step * fileStep][start.getY() + step * rankStep].isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public List<Square> getMovableFields(Square[][] board) {
        List<Square> destinations = new ArrayList<>();
        for (Move legalMove : legalMovesOn(board)) {
            destinations.add(legalMove.getEndPoint());
        }
        return destinations;
    }

    public List<Move> getMoves() {
        return legalMovesOn(squares);
    }

    private List<Move> legalMovesOn(Square[][] board) {
        List<Move> moves = new ArrayList<>();
        for (Square[] file : board) {
            for (Square destination : file) {
                Move candidate = new Move(color, square, destination);
                if (candidate.isAllowed(board, true)) {
                    moves.add(candidate);
                }
            }
        }
        return moves;
    }

    /**
     * Creates a copy of a piece according to it's subclass.
     *
     * @param square the square of the piece
     * @param color the color of the piece
     * @return the copied piece
     */
    public Piece createCopy(Square square, boolean color) {
        Piece copy;

        if (this instanceof Bishop) {
            copy = new Bishop(square, color);
        } else if (this instanceof King) {
            copy = new King(square, color);
        } else if (this instanceof Knight) {
            copy = new Knight(square, color);
        } else if (this instanceof Pawn) {
            copy = new Pawn(square, color);
        } else if (this instanceof Queen) {
            copy = new Queen(square, color);
        } else {
            copy = new Rook(square, color);
        }
        copy.moved = this.moved;
        return copy;
    }

    /**
     * Gives a piece a value for the AI
     *
     * @return the value of the piece
     */
    public int getValue() {
        if (this instanceof King) {
            return 3;
        }
        if (this instanceof Queen) {
            return 2;
        }
        return this instanceof Pawn ? 0 : 1;
    }

    /**
     * Checks if piece has moved yet.
     *
     * @return moved if piece has moved
     */
    public boolean hasMoved() {
        return moved;
    }

    /**
     * Set piece to moved when it gets moved.
     *
     * @param moved if the piece has moved
     */
    public void setMoved(boolean moved) {
        this.moved = moved;
    }

    public Square getSquare() {
        return square;
    }

    public void setSquare(Square square) {
        this.square = square;
    }

    /**
     * Checks with color a piece has.
     *
     * @return color if piece is black
     */
    public boolean isColor() {
        return color;
    }

    public void setColor(boolean color) {
        this.color = color;
    }
}
