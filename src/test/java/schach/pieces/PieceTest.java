package schach.pieces;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.Util;
import schach.game.Board;
import schach.game.Game;

public class PieceTest {

    /**
     * Resets the game after each test.
     */
    @AfterEach
    public void cleanUpEach() {
        Game.reset();
    }

    /**
     * Test method for getMoves() method
     */
    @Test
    public void testGetMoves() {
        Board.createBoard();
        Piece.squares = Board.SQUARES;
        System.out.println(
                Util.moveToInput(Board.SQUARES[1][1].getPiece().getMoves().get(0)));
        assertNotEquals(
                Util.moveToInput(Board.SQUARES[1][1].getPiece().getMoves().get(0)), "[1,2,3]");
        assertEquals(Util.moveToInput(Board.SQUARES[1][1].getPiece().getMoves().get(0)), "b2-b3");
    }

    /**
     * Test method for getValue() method
     */
    @Test
    public void testGetValue() {
        Board.createBoard();
        King king = new King(Board.SQUARES[2][2], false);
        assertSame(king.getValue(), 3);
        assertNotSame(king.getValue(), 1);
        Bishop bishop = new Bishop(Board.SQUARES[3][3], true);
        assertSame(bishop.getValue(), 1);
        assertNotSame(bishop.getValue(), 9);
    }

    /**
     * Test method for setColor() method
     */
    @Test
    public void testSetColor() {
        Board.createBoard();
        King king = new King(Board.SQUARES[2][2], false);
        king.setColor(true);
        assertTrue(king.isColor());
    }
}
