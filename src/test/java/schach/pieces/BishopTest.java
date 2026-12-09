package schach.pieces;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.game.Board;
import schach.game.Game;
import schach.game.Move;

public class BishopTest {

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
        Bishop bishop = new Bishop(Board.SQUARES[1][1], false);
        Board.SQUARES[1][1].setPiece(bishop);
        Piece.squares = Board.SQUARES;
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[7][7]);
        assertTrue(bishop.validMove());
        Board.SQUARES[6][6].setPiece(new Bishop(Board.SQUARES[6][6], true));
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[7][7]);
        assertFalse(bishop.validMove());
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[1][7]);
        assertFalse(bishop.validMove());
    }
}
