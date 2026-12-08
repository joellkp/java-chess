package schach.game;

import schach.Util;
import schach.pieces.Piece;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A human or computer-controlled side with an optional chess clock.
 *
 * @author Gruppe 18
 * @author joell
 */
public class Player {

    private static final int PRIORITY_LEVELS = 20;

    private boolean color; // false = white, true = black
    private boolean human;
    private ChessClock chessClock;

    public Player(boolean color, boolean human) {
        this.color = color;
        this.human = human;
    }

    /** Reads the playerOne[color,human] or playerTwo[color,human] savegame field. */
    public Player(String info) {
        String[] attributes = info.substring(10, info.length() - 1).split(",");
        this.color = Boolean.parseBoolean(attributes[0]);
        this.human = Boolean.parseBoolean(attributes[1]);
    }

    public List<Move> getPossibleMoves() {
        Piece.squares = Board.SQUARES;
        List<Piece> pieces = color ? Board.BLACK_PIECES : Board.WHITE_PIECES;
        List<Move> possibleMoves = new ArrayList<>();

        for (Piece piece : pieces) {
            possibleMoves.addAll(piece.getMoves());
        }
        return possibleMoves;
    }

    /** Groups legal moves by score, best first. */
    public List<List<Move>> givePriority(List<Move> moves) {
        List<List<Move>> priorityLists = new ArrayList<>();

        for (int level = 0; level < PRIORITY_LEVELS; level++) {
            priorityLists.add(new ArrayList<>());
        }
        for (Move move : moves) {
            int priority = Math.max(0, Math.min(PRIORITY_LEVELS - 1, move.getPriority(this)));
            priorityLists.get(priority).add(move);
        }
        return priorityLists;
    }

    /** Breaks ties within a score group at random. */
    public void makeMove() {
        List<List<Move>> priorityLists = givePriority(getPossibleMoves());
        for (List<Move> candidates : priorityLists) {
            if (candidates.isEmpty()) {
                continue;
            }
            int index = candidates.size() == 1 ? 0 : new Random().nextInt(candidates.size());
            Move chosen = candidates.get(index);
            try {
                Game.currentMatch.moveHandler(chosen, true);
                Game.currentMatch.getInput().setCurrentInput(Util.moveToInput(chosen));
                return;
            } catch (RuntimeException ignored) {
                // A failed candidate leaves the lower-ranked groups available as fallbacks.
            }
        }
    }

    /** Returns friendly pieces attacked by the opponent and defended by no friendly piece. */
    public List<Piece> getThreatenedNoProtectedPieces(Square[][] squares) {
        List<Piece> ownPieces = new ArrayList<>();
        Board.addPieces(squares, ownPieces, color);
        List<Piece> opponents = new ArrayList<>();
        Board.addPieces(squares, opponents, !color);
        List<Piece> threatenedPieces = new ArrayList<>();
        for (Piece piece : ownPieces) {
            Square square = piece.getSquare();
            if (square.isThreatened(squares, opponents, true) && !square.isThreatened(squares, ownPieces, true)) {
                threatenedPieces.add(piece);
            }
        }
        return threatenedPieces;
    }

    public boolean isColor() {
        return color;
    }

    public void setColor(boolean color) {
        this.color = color;
    }

    public boolean isHuman() {
        return human;
    }

    public void setHuman(boolean human) {
        this.human = human;
    }

    public ChessClock getChessClock() {
        return chessClock;
    }

    public void setChessClock(ChessClock chessClock) {
        this.chessClock = chessClock;
    }
}
