package schach.pieces;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.game.Board;
import schach.game.Game;
import schach.game.Move;

public class KnightTest {

    /**
     * Resets the game after each test.
     */
    @AfterEach
    public void cleanUpEach() {
        Game.reset();
    }

    /**
     * Test method for validMove() method
     */
    @Test
    public void testValidMove() {
        Board.createSquares();
        Knight knight = new Knight(Board.SQUARES[1][1], false);
        Board.SQUARES[1][1].setPiece(knight);
        Piece.squares = Board.SQUARES;
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[2][3]);
        assertTrue(knight.validMove());
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[2][2]);
        assertFalse(knight.validMove());
    }
}
