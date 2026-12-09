package schach;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.game.Board;
import schach.game.Game;
import schach.game.Move;

public class UtilTest {

    /**
     * Resets the game after each test.
     */
    @AfterEach
    public void cleanUpEach() {
        Game.reset();
    }

    /**
     * Test method for charToNum() method
     */
    @Test
    public void testCharToNum() {
        assertEquals(0, Util.charToNum('a'));
        assertEquals(1, Util.charToNum('b'));
        assertNotEquals(5, Util.charToNum('c'));
        assertNotEquals("b", Util.charToNum('d'));
        assertEquals(0, Util.charToNum('z'));
    }

    /**
     * Test method for numToChar() method
     */
    @Test
    public void testNumToChar() {
        assertEquals('a', Util.numToChar(0));
        assertEquals('b', Util.numToChar(1));
        assertNotEquals(5, Util.numToChar(2));
        assertNotEquals('z', Util.numToChar(3));
        assertEquals(0, Util.numToChar(9));
    }

    /**
     * Test method for isValidChar() method
     */
    @Test
    public void testIsValidChar() {
        assertTrue(Util.isValidChar('a'));
        assertTrue(Util.isValidChar('b'));
        assertFalse(Util.isValidChar('z'));
        assertFalse(Util.isValidChar('i'));
    }

    /**
     * Test method for isValidNum() method
     */
    @Test
    public void testIsValidNum() {
        assertFalse(Util.isValidNum('a'));
        assertFalse(Util.isValidNum('0'));
        assertTrue(Util.isValidNum('1'));
        assertTrue(Util.isValidNum('2'));
        assertFalse(Util.isValidNum('9'));
    }

    /**
     * Test method for moveToInput() method
     */
    @Test
    public void testMoveToInput() {
        Board.createBoard();
        Move move = new Move(false, Board.SQUARES[2][2], Board.SQUARES[2][3]);
        assertEquals(Util.moveToInput(move), "c3-c4");
        assertNotEquals(Util.moveToInput(move), "c5-c8");
        Move move2 = new Move(true, Board.SQUARES[6][6], Board.SQUARES[6][5]);
        assertEquals(Util.moveToInput(move2), "g7-g6");
        assertNotEquals(Util.moveToInput(move2), "dahajjd");
    }
}
