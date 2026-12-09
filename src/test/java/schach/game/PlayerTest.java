package schach.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.pieces.Pawn;

public class PlayerTest {
    /**
     * Resets the game after each test
     */
    @AfterEach
    public void cleanUpEach() {
        Game.reset();
    }

    /**
     * Test method for getThreatenedNotProtectedPieces() method
     */
    @Test
    public void testGetThreatenedNotProtectedPieces() {
        Board.createBoard();
        Player black = new Player(true, true);
        Square pawnSquare = Board.SQUARES[3][4];
        pawnSquare.setPiece(new Pawn(pawnSquare, true));
        Square attacker = Board.SQUARES[2][3];
        attacker.setPiece(new Pawn(attacker, false));
        assertTrue(black.getThreatenedNoProtectedPieces(Board.SQUARES).contains(pawnSquare.getPiece()));
        Square defender = Board.SQUARES[4][5];
        defender.setPiece(new Pawn(defender, true));
        assertFalse(black.getThreatenedNoProtectedPieces(Board.SQUARES).contains(pawnSquare.getPiece()));
    }

    /**
     * Test method for isColor() method
     */
    @Test
    public void testIsColor() {
        Player player1 = new Player(true, true);
        Player player2 = new Player(false, true);
        assertTrue(player1.isColor());
        assertFalse(player2.isColor());
    }

    /**
     * Test method for setColor() method
     */
    @Test
    public void testSetColor() {
        Player player1 = new Player(true, true);
        Player player2 = new Player(false, true);
        player1.setColor(false);
        player2.setColor(true);
        assertTrue(player2.isColor());
        assertFalse(player1.isColor());
    }

    /**
     * Test method for isHuman() method
     */
    @Test
    public void testIsHuman() {
        Player player1 = new Player(true, true);
        Player player2 = new Player(false, false);
        assertTrue(player1.isHuman());
        assertFalse(player2.isHuman());
    }

    /**
     * Test method for setHuman() method
     */
    @Test
    public void testSetHuman() {
        Player player2 = new Player(false, false);
        assertFalse(player2.isHuman());
        player2.setHuman(true);
        assertTrue(player2.isHuman());
    }

    @Test
    public void computerChoosesALegalMoveForEachColor() {
        Match match = new Match(new Player(false, false), new Player(true, false));
        Game.currentMatch = match;
        for (int ply = 0; ply < 2; ply++) {
            match.getTurn().makeMove();
            assertEquals(ply + 1, match.getHistory().size());
            assertEquals(match.getTurn().isColor(), match.getHistory().get(ply).isPlayerColor());
            match.swapTurn();
        }
    }
}
