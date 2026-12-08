package schach.game;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.pieces.Pawn;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for player class
 */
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
        Player Player1 = new Player(true, true );
        Player Player2 = new Player(false, true );
        assertTrue(Player1.isColor());
        assertFalse(Player2.isColor());
    }

    /**
     * Test method for setColor() method
     */
    @Test
    public void testSetColor() {
        Player Player1 = new Player(true, true );
        Player Player2 = new Player(false, true );
        Player1.setColor(false);
        Player2.setColor(true);
        assertTrue(Player2.isColor());
        assertFalse(Player1.isColor());
    }

    /**
     * Test method for isHuman() method
     */
    @Test
    public void testIsHuman() {
        Player Player1 = new Player(true, true );
        Player Player2 = new Player(false, false );
        assertTrue(Player1.isHuman());
        assertFalse(Player2.isHuman());
    }

    /**
     * Test method for setHuman() method
     */
    @Test
    public void testSetHuman() {
        Player Player2 = new Player(false, false );
        assertFalse(Player2.isHuman());
        Player2.setHuman(true);
        assertTrue(Player2.isHuman());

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
