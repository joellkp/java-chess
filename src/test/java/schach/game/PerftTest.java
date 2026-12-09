package schach.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.pieces.Bishop;
import schach.pieces.Knight;
import schach.pieces.Pawn;
import schach.pieces.Piece;
import schach.pieces.Queen;
import schach.pieces.Rook;

/** Reference counts of legal move sequences ("perft"). Each capture and promotion is undone. */
public class PerftTest {
    @AfterEach
    public void reset() {
        Game.reset();
    }

    @Test
    public void initialPositionThroughFourPlies() {
        Match match = new Match(new Player(false, true), new Player(true, true));
        assertCounts(match, 20, 400, 8902, 197281);
    }

    @Test
    public void kiwipeteRetainsCastlingAndPromotionBranches() {
        assertCounts(position("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R"), 48, 2039, 97862);
    }

    @Test
    public void rookAndPawnEndgame() {
        assertCounts(position("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8"), 14, 191, 2812);
    }

    private void assertCounts(Match match, int... expected) {
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], leaves(match, i + 1), "depth " + (i + 1));
        }
    }

    private int leaves(Match match, int depth) {
        int count = 0;
        for (Move move : match.getTurn().getPossibleMoves()) {
            String choices = move.getType() == 2 ? "QRBK" : "Q";
            if (depth == 1) {
                count += choices.length();
                continue;
            }
            for (char choice : choices.toCharArray()) {
                move.setPromotion(choice);
                assertTrue(match.moveHandler(move, true));
                match.swapTurn();
                count += leaves(match, depth - 1);
                match.swapTurn();
                move.undo(Board.SQUARES);
                match.getHistory().remove(match.getHistory().size() - 1);
            }
        }
        return count;
    }

    // Both reference positions start with White to move and no en-passant target.
    private Match position(String placement) {
        Match match = new Match(new Player(false, true), new Player(true, true));
        Board.createSquares();
        Board.WHITE_PIECES.clear();
        Board.BLACK_PIECES.clear();
        int rank = 7;
        for (String row : placement.split("/")) {
            int file = 0;
            for (char symbol : row.toCharArray()) {
                if (Character.isDigit(symbol)) {
                    file += Character.digit(symbol, 10);
                    continue;
                }
                Square square = Board.SQUARES[file++][rank];
                boolean black = Character.isLowerCase(symbol);
                Piece piece;
                switch (Character.toLowerCase(symbol)) {
                    case 'k':
                        piece = black ? Board.BLACK_KING : Board.WHITE_KING;
                        break;
                    case 'q':
                        piece = new Queen(square, black);
                        break;
                    case 'r':
                        piece = new Rook(square, black);
                        break;
                    case 'b':
                        piece = new Bishop(square, black);
                        break;
                    case 'n':
                        piece = new Knight(square, black);
                        break;
                    case 'p':
                        piece = new Pawn(square, black);
                        break;
                    default:
                        throw new IllegalArgumentException(row);
                }
                square.setPiece(piece);
                piece.setSquare(square);
            }
            rank--;
        }
        Board.addPieces(Board.SQUARES, Board.WHITE_PIECES, false);
        Board.addPieces(Board.SQUARES, Board.BLACK_PIECES, true);
        return match;
    }
}
