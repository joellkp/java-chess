package schach.game;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.pieces.King;
import schach.pieces.Queen;

import java.io.ByteArrayInputStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for match class
 */
public class MatchTest {

    /**
     * Resets the game after each test.
     */
    @AfterEach
    public void cleanUpEach() {
        Game.reset();
    }

    /**
     * Test method run() method
     * @throws InterruptedException to sleep main Thread
     */
    @Test
    public void testRun() throws InterruptedException {
        Game.useGUI = false;
        Game.currentMatch = new Match( new Player( false, true ), new Player( true, true ) );
        System.setIn(new ByteArrayInputStream( "a2-a3\nb7-b5\na3-a4".getBytes() ) );
        Game.currentMatch.getInput().setScanner( new Scanner(System.in) );
        Thread runThread = new Thread( new Runnable() {
            @Override
            public void run() {
                Game.currentMatch.run();
            }
        } );
        runThread.start();
        Thread.sleep( 5000 );
        Game.currentMatch.active = false;
        Thread.sleep( 1000 );
        runThread.interrupt();
        Thread.sleep( 2000 );
        assertEquals( "a3-a4", Game.currentMatch.getInput().getCurrentInput() );
    }

    /**
     * Test method for checkGameStatus() method
     */
    @Test
    public void testCheckGameStatus() {
        Player playerB = new Player(true, true);
        Game.currentMatch = new Match(new Player(false,true), playerB);
        assertFalse(Game.currentMatch.isCheck());
        Board.createBoard();
        Board.BLACK_KING.setSquare(Board.SQUARES[7][2]);
        Board.SQUARES[4][7].removePiece();
        Board.SQUARES[7][2].setPiece(Board.BLACK_KING);
        assertTrue(Game.currentMatch.active);
        Board.WHITE_PIECES.clear();
        Board.BLACK_PIECES.clear();
        Board.createBoard();
        Queen queen = new Queen(Board.SQUARES[7][3], true);
        Board.SQUARES[7][3].setPiece(queen);
        Board.BLACK_PIECES.add(queen);
        Board.BLACK_PIECES.remove(Board.SQUARES[3][7].getPiece());
        Board.WHITE_PIECES.remove(Board.SQUARES[5][1].getPiece());
        Board.WHITE_PIECES.remove(Board.SQUARES[6][1].getPiece());
        Board.SQUARES[3][7].removePiece();
        Board.SQUARES[5][1].removePiece();
        Board.SQUARES[6][1].removePiece();
        Game.currentMatch.setTurn(playerB);
        Game.currentMatch.determineGameStatus();
        Game.currentMatch.handleStatus();
        assertFalse(Game.currentMatch.active);
    }

    /**
     * Test method for isCheck() method
     */
    @Test
    public void testIsCheck() {
        Match match = new Match(new Player(false,true),new Player(true,true));
        assertFalse(match.isCheck());
        Board.createBoard();
        Board.BLACK_KING.setSquare(Board.SQUARES[7][2]);
        Board.SQUARES[4][7].removePiece();
        Board.SQUARES[7][2].setPiece(Board.BLACK_KING);
        assertTrue(match.isCheck());
    }

    /**
     * Test method for isCheckMate() method
     */
    @Test
    public void testIsCheckMate() {
        Match match = new Match(new Player(false,true),new Player(true,true));
        Board.createBoard();
        Queen queen = new Queen(Board.SQUARES[7][3], true);
        Board.SQUARES[7][3].setPiece(queen);
        Board.BLACK_PIECES.add(queen);
        Board.BLACK_PIECES.remove(Board.SQUARES[3][7].getPiece());
        Board.WHITE_PIECES.remove(Board.SQUARES[5][1].getPiece());
        Board.WHITE_PIECES.remove(Board.SQUARES[6][1].getPiece());
        Board.SQUARES[5][1].removePiece();
        Board.SQUARES[6][1].removePiece();
        assertFalse(match.isCheckMate());

    }

    /**
     * Test method for isRemi() method
     */
    @Test
    public void testIsRemi() {
        Player playerB = new Player(true, true);
        Match match = new Match(new Player(false,true), playerB);
        assertFalse(match.isRemi());
        Board.createSquares();
        King kingS = new King(Board.SQUARES[7][7],false);
        Board.SQUARES[7][7].setPiece(kingS);
        King kingW = new King(Board.SQUARES[0][0],false);
        Board.SQUARES[0][0].setPiece(kingW);
        Board.WHITE_PIECES.clear();
        Board.BLACK_PIECES.clear();
        Board.WHITE_PIECES.add(kingW);
        Board.BLACK_PIECES.add(kingS);
        assertTrue(match.isRemi());

    }

    /**
     * Test method for checkEnPassanteSquare() method
     */
    @Test
    public void testCheckEnPassanteSquare() {
        Board.createBoard();
        Board.enPassanteSquare = Board.SQUARES[0][5];
        Match match = new Match(new Player(false, true), new Player(true, true));
        match.checkEnPassanteSquare();
        assertNull(Board.enPassanteSquare);
    }

    /**
     * Test method for moveHandler() method
     */
    @Test
    public void testMoveHandler() {
        Player player = new Player(false, true);
        Match match = new Match(new Player(false,true), player);
        Board.createBoard();
        Move move1 = new Move(false,Board.SQUARES[1][1],Board.SQUARES[1][2]);
        assertTrue(match.moveHandler(move1, false));
        Move move2 = new Move(false,Board.SQUARES[7][7],Board.SQUARES[7][6]);
        assertFalse(match.moveHandler(move2, false));
    }
}