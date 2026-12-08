package schach.game;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.Util;
import schach.controller.ConsoleInput;
import schach.pieces.Piece;
import schach.pieces.Pawn;
import schach.pieces.Rook;
import schach.pieces.Bishop;
import schach.pieces.Queen;
import schach.pieces.King;
import schach.pieces.Knight;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for move class
 */
public class MoveTest {

    // For testing undo
    public static Move undoMove;

    /**
     * Resets the game after each test
     */
    @AfterEach
    public void cleanUpEach() {
        Game.reset();
    }

    /**
     * Test method for isAllowed() method
     */
    @Test
    public void testIsAllowed(){
        Square[][] squares = new Square[0][1];
        Square startPoint = new Square(1,1);
        Square endPoint = new Square(1,2);
        Move move = new Move(false,startPoint,endPoint);
        assertFalse(move.isAllowed(squares,true));
    }

    /**
     * Test method for isCheckAfter() method
     */
    @Test
    public void testIsCheckAfter() {
        Board.createBoard();
        Square startPoint = Board.SQUARES[1][1];
        Square endPoint = Board.SQUARES[1][2];
        Move move = new Move(true, startPoint, endPoint);
        move.simulationBoard.createBoardCopy();
        assertFalse(move.isCheckAfter());
    }

    /**
     * Test method for execute() method
     */
    @Test
    public void testExecute() {
        Board.createBoard();
        Piece before = Board.SQUARES[1][1].getPiece();
        Move move = new Move(false, Board.SQUARES[1][1], Board.SQUARES[1][2]);
        move.execute(Board.SQUARES);
        assertEquals(before, Board.SQUARES[1][2].getPiece());
    }

    /**
     * Test method for executeRochade() method
     */
    @Test
    public void testExecuteRochade() {
        Board.createBoard();
        Board.SQUARES[5][0].removePiece();
        Board.SQUARES[6][0].removePiece();

        undoMove = new Move(false, Board.SQUARES[4][0], Board.SQUARES[6][0]);
        assertTrue(undoMove.isAllowed(Board.SQUARES, false));
        assertEquals(4, undoMove.getType());
        undoMove.execute(Board.SQUARES);
        assertEquals(Board.SQUARES[6][0].getPiece().getClass(), King.class);
    }

    /**
     * Test method for executePawnTrans() method
     */
    @Test
    public void testExecutePawnTrans() {
        Game.currentMatch = new Match(new Player(false, true), new Player(true, true));
        ConsoleInput input = Game.currentMatch.getInput();
        Board.createBoard();
        Square startPoint = new Square(1,1);
        Pawn pawn = new Pawn(startPoint, false);
        startPoint.setPiece(pawn);
        Square endPoint = new Square(1,2);
        input.setCurrentInput("a1-a2");
        Move move = new Move(false, startPoint, endPoint);
        move.executePawnTrans(Board.SQUARES);
        Square queenPosition = new Square(4,4);
        Queen queen = new Queen(queenPosition,false);
        assertEquals(startPoint.getPiece().getClass(), queen.getClass());
        input.setCurrentInput("a1-a2Q");
        Move move2 = new Move(false, startPoint, endPoint);
        move2.executePawnTrans(Board.SQUARES);
        Square queenPosition2 = new Square(4,4);
        Queen queen2 = new Queen(queenPosition2,false);
        assertEquals(startPoint.getPiece().getClass(), queen2.getClass());
        input.setCurrentInput("a1-a2R");
        Move move3 = new Move(false, startPoint, endPoint);
        move3.executePawnTrans(Board.SQUARES);
        Square queenPosition3 = new Square(4,4);
        Rook rook = new Rook(queenPosition3,false);
        assertEquals(startPoint.getPiece().getClass(), rook.getClass());
        input.setCurrentInput("a1-a2K");
        Move move4 = new Move(false, startPoint, endPoint);
        move4.executePawnTrans(Board.SQUARES);
        Square queenPosition4 = new Square(4,4);
        Knight knight = new Knight(queenPosition4,false);
        assertEquals(startPoint.getPiece().getClass(), knight.getClass());
        input.setCurrentInput("a1-a2B");
        Move move5 = new Move(false, startPoint, endPoint);
        move5.executePawnTrans(Board.SQUARES);
        Square queenPosition5 = new Square(4,4);
        Bishop bishop = new Bishop(queenPosition5,false);
        assertEquals(startPoint.getPiece().getClass(), bishop.getClass());
        input.setCurrentInput(null);
    }

    /**
     * Test method for executeEnPassante() method.
     */
    @Test
    public void testExecuteEnPassante()
    {
        Game.currentMatch = new Match( new Player( Util.WHITE, true ), new Player( Util.BLACK, true ) );
        Match match = Game.currentMatch;
        match.moveHandler( new Move ( Util.WHITE, Board.SQUARES[0][1], Board.SQUARES[0][3]), false);
        match.moveHandler( new Move ( Util.BLACK, Board.SQUARES[7][6], Board.SQUARES[7][5]), false);
        match.moveHandler( new Move ( Util.WHITE, Board.SQUARES[0][3], Board.SQUARES[0][4]), false);
        match.moveHandler( new Move ( Util.BLACK, Board.SQUARES[1][6], Board.SQUARES[1][4]), false);
        undoMove = new Move ( Util.WHITE, Board.SQUARES[0][4], Board.SQUARES[1][5]);
        match.moveHandler( undoMove, false);

        assertEquals( Board.BEATEN_PIECES.get(0).getClass().getSimpleName(), "Pawn");
    }

    /**
     * Test method for undo() method.
     */
    @Test
    public void testUndo()
    {
        Board.createBoard();
        Move move = new Move( Util.WHITE, Board.SQUARES[0][1], Board.SQUARES[0][3] );
        move.execute( Board.SQUARES );
        move.undo( Board.SQUARES );
        assertEquals( Board.SQUARES[0][1].getPiece().getClass().getSimpleName(), "Pawn" );

        Game.reset();
        testExecuteRochade();
        undoMove.undo( Board.SQUARES );
        assertEquals(Board.SQUARES[4][0].getPiece().getClass(), King.class);

        Game.reset();
        testExecuteEnPassante();
        undoMove.undo( Board.SQUARES );
        assertTrue( Board.BEATEN_PIECES.isEmpty() );
    }

    /**
     * Test method for beatenPiece() method
     */
    @Test
    public void testBeatenPiece() {
        Board.createBoard();
        Square square1 = new Square(1,1);
        Square square2 = new Square(2,2);
        Move move1 = new Move(true, square1,square2);
        Pawn pawn1 = new Pawn(square1,true);
        move1.beatenPiece(pawn1);
        assertNull(move1.getToBeBeatenPiece());

    }

    /**
     * Test method for isPlayerColor() method
     */
    @Test
    public void testIsPlayerColor() {
        Square square1 = new Square(1,1);
        Square square2 = new Square(2,2);
        Move move1 = new Move(true, square1,square2);
        Move move2 = new Move(false, square1,square2);
        assertTrue(move1.isPlayerColor());
        assertFalse(move2.isPlayerColor());

    }

    /**
     * Test method for getStartPoint() method
     */
    @Test
    public void testGetStartPoint() {
        Square square1 = new Square(1,1);
        Square square2 = new Square(2,2);
        Move move1 = new Move(true, square1,square2);
        assertEquals(square1,move1.getStartPoint());
        assertNotEquals(square2,move1.getStartPoint());

    }

    /**
     * Test method for getEndPoint() method
     */
    @Test
    public void testGetEndPoint() {
        Square square1 = new Square(1,1);
        Square square2 = new Square(2,2);
        Move move1 = new Move(true, square1,square2);
        assertEquals(square2,move1.getEndPoint());
        assertNotEquals(square1,move1.getEndPoint());

    }

    /**
     * Test method for setType() method
     */
    @Test
    public void testSetType() {
        Square square1 = new Square(1,1);
        Square square2 = new Square(2,2);
        Move move1 = new Move(true, square1,square2);
        move1.setType(0);
        assertEquals(0,move1.getType());
        assertNotEquals(1, move1.getType());
        move1.setType(1);
        assertEquals(1, move1.getType());
        assertNotEquals(0, move1.getType());
    }

    /**
     * Test method for getToBeBeatenPiece() method
     */
    @Test
    public void testGetToBeBeatenPiece() {
        Square startPoint = new Square(1,1);
        Square endPoint = new Square(1,2);
        Move move1 = new Move(true, startPoint, endPoint);
        assertNull(move1.getToBeBeatenPiece());
    }
}