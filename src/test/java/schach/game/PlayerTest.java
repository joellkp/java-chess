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
        Player player = new Player(true,true);
        Pawn pawn = new Pawn(Board.SQUARES[5][5],false);
        Board.SQUARES[5][5].setPiece(pawn);
        assertSame(player.getThreatenedNoProtectedPieces(Board.SQUARES).get(0), Board.SQUARES[6][6].getPiece());
        assertNotSame(player.getThreatenedNoProtectedPieces(Board.SQUARES).get(1), Board.SQUARES[1][1].getPiece());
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

    /**
     * Tests the AI by playing against itself
     * @throws InterruptedException to sleep the main thread
     */
    @Test
    public void testAI() throws InterruptedException {
        Game.useGUI = false;
        Game.currentMatch = new Match(new Player(false, false), new Player(true, false));
        Thread runThread = new Thread(new Runnable() {
            @Override
            public void run() {
                Game.currentMatch.run();
            }
        });
        runThread.start();
        Thread.sleep(300);
        new SaveGame( Game.currentMatch );
        runThread.interrupt();
        Thread.sleep(300);
        assertTrue(Game.currentMatch.getHistory().size() > 20 || !Game.currentMatch.active);
    }
}