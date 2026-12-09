package schach.pieces;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.game.Board;
import schach.game.Game;
import schach.game.Move;

public class PawnTest {

    /**
     * Resets the game after each test.
     */
    @AfterEach
    public void cleanUpEach() {
        Game.reset();
    }

    /**
     * Test method for validMove() method()
     */
    @Test
    public void testValidMove() {
        Board.createSquares();
        Pawn pawn = new Pawn(Board.SQUARES[1][1], false);
        Board.SQUARES[1][1].setPiece(pawn);
        Piece.squares = Board.SQUARES;
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[1][7]);
        assertFalse(pawn.validMove());
    }

    /**
     * Test method for isValidWhite() method
     */
    @Test
    public void testIsValidWhite() {
        Board.createSquares();
        Pawn pawn = new Pawn(Board.SQUARES[1][1], false);
        Board.SQUARES[1][1].setPiece(pawn);
        Piece.squares = Board.SQUARES;
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[1][2]);
        assertTrue(pawn.isValidWhite());
    }

    /**
     * Test method for hasNotMovedWhite() method
     */
    @Test
    public void testHasNotMovedWhite() {
        Board.createSquares();
        Pawn pawn = new Pawn(Board.SQUARES[1][1], false);
        Board.SQUARES[1][1].setPiece(pawn);
        Piece.squares = Board.SQUARES;

        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[1][2]);
        assertTrue(pawn.hasNotMovedWhite());
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[1][3]);
        assertTrue(pawn.hasNotMovedWhite());
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[1][4]);
        assertFalse(pawn.hasNotMovedWhite());
    }

    /**
     * Test method for moveForwardWhite() method
     */
    @Test
    public void testMoveForwardWhite() {
        Board.createSquares();
        Pawn pawn = new Pawn(Board.SQUARES[1][1], false);
        pawn.setMoved(true);
        Board.SQUARES[1][1].setPiece(pawn);
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[1][2]);
        Piece.squares = Board.SQUARES;
        assertTrue(pawn.moveForwardWhite());
    }

    /**
     * Test method for moveDiagonalWhite() method
     */
    @Test
    public void testMoveDiagonalWhite() {
        Board.createSquares();
        Pawn pawn = new Pawn(Board.SQUARES[1][1], false);
        Board.SQUARES[1][1].setPiece(pawn);
        Board.SQUARES[2][2].setPiece(new Pawn(Board.SQUARES[2][2], true));
        Piece.move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[2][2]);
        Piece.squares = Board.SQUARES;
        assertTrue(pawn.moveDiagonalWhite());
    }

    /**
     * Test method for enPassanteWhite() method
     */
    @Test
    public void testEnPassanteWhite() {
        Board.createSquares();
        Pawn pawn = new Pawn(Board.SQUARES[1][4], false);
        Board.SQUARES[1][4].setPiece(pawn);
        Board.SQUARES[2][4].setPiece(new Pawn(Board.SQUARES[2][4], true));
        Board.enPassanteSquare = Board.SQUARES[2][5];
        Piece.squares = Board.SQUARES;
        Piece.move = new Move(false, Board.SQUARES[1][4], Board.SQUARES[2][5]);
        assertTrue(pawn.enPassanteWhite());
    }

    /**
     * Test method for isValidBlack() method
     */
    @Test
    public void testIsValidBlack() {
        Board.createSquares();
        Pawn pawn = new Pawn(Board.SQUARES[1][1], true);
        Board.SQUARES[1][6].setPiece(pawn);
        Piece.squares = Board.SQUARES;
        Piece.move = new Move(true, Board.SQUARES[1][6], Board.SQUARES[1][5]);
        assertTrue(pawn.isValidBlack());
    }

    /**
     * Test method for hasNotMovedBlack() method
     */
    @Test
    public void testHasNotMovedBlack() {
        Board.createSquares();
        Pawn pawn = new Pawn(Board.SQUARES[1][1], true);
        Board.SQUARES[1][6].setPiece(pawn);
        Piece.squares = Board.SQUARES;

        Piece.move = new Move(true, Board.SQUARES[1][6], Board.SQUARES[1][5]);
        assertTrue(pawn.hasNotMovedBlack());
        Piece.move = new Move(true, Board.SQUARES[1][6], Board.SQUARES[1][4]);
        assertTrue(pawn.hasNotMovedBlack());
        Piece.move = new Move(true, Board.SQUARES[1][6], Board.SQUARES[1][3]);
        assertFalse(pawn.hasNotMovedBlack());
    }

    /**
     * Test method for moveForwardBlack() method
     */
    @Test
    public void testMoveForwardBlack() {
        Board.createSquares();
        Pawn pawn = new Pawn(Board.SQUARES[1][6], true);
        pawn.setMoved(true);
        Board.SQUARES[1][6].setPiece(pawn);
        Piece.move = new Move(true, Board.SQUARES[1][6], Board.SQUARES[1][5]);
        Piece.squares = Board.SQUARES;
        assertTrue(pawn.moveForwardBlack());
    }

    /**
     * Test method for moveDiagonalBlack() method
     */
    @Test
    public void testMoveDiagonalBlack() {
        Board.createSquares();
        Pawn pawn = new Pawn(Board.SQUARES[1][6], true);
        Board.SQUARES[1][6].setPiece(pawn);
        Board.SQUARES[2][5].setPiece(new Pawn(Board.SQUARES[2][5], false));
        Piece.move = new Move(true, Board.SQUARES[1][6], Board.SQUARES[2][5]);
        Piece.squares = Board.SQUARES;
        assertTrue(pawn.moveDiagonalBlack());
    }

    /**
     * Test method for enPassanteBlack() method
     */
    @Test
    public void testEnPassanteBlack() {
        Board.createSquares();
        Pawn pawn = new Pawn(Board.SQUARES[1][3], true);
        Board.SQUARES[1][3].setPiece(pawn);
        Board.SQUARES[2][3].setPiece(new Pawn(Board.SQUARES[2][3], false));
        Board.enPassanteSquare = Board.SQUARES[2][2];
        Piece.squares = Board.SQUARES;
        Piece.move = new Move(true, Board.SQUARES[1][3], Board.SQUARES[2][2]);
        assertTrue(pawn.enPassanteBlack());
    }
}
