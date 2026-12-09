package schach.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.pieces.King;
import schach.pieces.Pawn;
import schach.pieces.Queen;

public class BoardTest {

    /**
     * Resets the board after each test
     */
    @AfterEach
    public void cleanUpEach() {
        Game.reset();
    }

    /**
     * Test method for createBoard() method
     */
    @Test
    public void testCreateBoard() {
        Board.createBoard();
        assertEquals(
                Board.SQUARES[0][0].getPiece().getClass(),
                Board.WHITE_PIECES.get(0).getClass());
    }

    /**
     * Test method for createSquares() method
     */
    @Test
    public void testCreateSquares() {
        Square square1 = new Square(1, 1);
        Board.createSquares();
        assertEquals(square1.getX(), Board.SQUARES[1][1].getX());
        assertNotEquals(square1.getX(), Board.SQUARES[2][2].getX());
    }

    /**
     * Test method for getKing() method
     */
    @Test
    public void testGetKing() {
        Board.createBoard();
        Square[][] squares = new Square[4][7];
        assertEquals(Board.getKing(true, squares).getClass(), King.class);
        assertFalse(Board.getKing(true, squares).isColor());
    }

    /**
     * Test method for listContains() method
     */
    @Test
    public void testListContains() {
        Board.createBoard();
        assertTrue(Board.listContains(true, Pawn.class));
        assertTrue(Board.listContains(false, Queen.class));
    }

    /**
     * Test method for getSquaresCopy() method
     */
    @Test
    public void testGetSquaresCopy() {
        Board.createBoard();
        Board copy = new Board();
        copy.createBoardCopy();
        assertNotEquals(Board.SQUARES, copy.getSquaresCopy());
    }
}
