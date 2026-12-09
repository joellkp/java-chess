package schach.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.Util;
import schach.pieces.Pawn;
import schach.pieces.Rook;

public class SquareTest {

    /**
     * Resets the game after each test
     */
    @AfterEach
    public void cleanUpAfter() {
        Game.reset();
    }

    /**
     * Test method for square() method (constructor)
     */
    @Test
    public void testSquare() {
        Square square2 = new Square(1, 1);
        Pawn pawn = new Pawn(square2, true);
        square2.setPiece(pawn);
        Square square1 = new Square(1, 1, pawn);
        assertEquals(square1.getPiece(), square2.getPiece());
    }

    /**
     * Test method for isThreatened() method
     */
    @Test
    public void testIsThreatened() {
        Board.createBoard();
        Rook rookA = new Rook(Board.SQUARES[0][3], false);
        Board.SQUARES[0][3].setPiece(rookA);
        Board.WHITE_PIECES.add(rookA);
        assertTrue(Board.SQUARES[0][6].isThreatened(Board.SQUARES, Util.WHITE, false));
        assertTrue(Board.SQUARES[0][6].isThreatened(Board.SQUARES, Util.BLACK, false));

        Rook rookB = new Rook(Board.SQUARES[7][3], true);
        Board.SQUARES[7][3].setPiece(rookB);
        Board.BLACK_PIECES.add(rookB);
        assertTrue(Board.SQUARES[7][1].isThreatened(Board.SQUARES, Board.BLACK_PIECES, false));
        // The white rook on h1 defends its own pawn on h2.
        assertTrue(Board.SQUARES[7][1].isThreatened(Board.SQUARES, Board.WHITE_PIECES, false));
    }

    /**
     * Test method for removePiece() method
     */
    @Test
    public void testRemovePiece() {
        Board.createBoard();
        Board.SQUARES[1][1].removePiece();
        assertTrue(Board.SQUARES[1][1].isEmpty());
        assertNull(Board.SQUARES[1][1].getPiece());
    }

    /**
     * Test method for isEmpty() method
     */
    @Test
    public void testIsEmpty() {
        Board.createBoard();
        assertFalse(Board.SQUARES[1][1].isEmpty());
        assertTrue(Board.SQUARES[4][4].isEmpty());
    }

    /**
     * Test method for setEmpty() method
     */
    @Test
    public void testSetEmpty() {
        Board.createBoard();
        assertFalse(Board.SQUARES[1][1].isEmpty());
        Board.SQUARES[1][1].setEmpty(true);
        assertTrue(Board.SQUARES[1][1].isEmpty());
    }
}
