package schach.pieces;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.game.Board;
import schach.game.Game;
import schach.game.Move;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for rook class
 */
public class RookTest {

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
        Rook rook = new Rook(Board.SQUARES[1][1], false);
        Board.SQUARES[1][1].setPiece(rook);
        Piece.squares = Board.SQUARES;
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[1][7]);
        assertTrue(rook.validMove());
        Board.SQUARES[1][6].setPiece(new Rook(Board.SQUARES[1][6], true));
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[1][7]);
        assertFalse(rook.validMove());
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[7][7]);
        assertFalse(rook.validMove());
    }
}