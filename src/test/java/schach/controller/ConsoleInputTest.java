package schach.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.game.Game;
import schach.game.Match;
import schach.game.Player;

import java.io.ByteArrayInputStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for console input class
 */
public class ConsoleInputTest {

    public static ConsoleInput input = new ConsoleInput();

    /**
     * Resets the game after each test.
     */
    @AfterEach
    public void cleanUpEach() {
        Game.reset();
    }

    /**
     * Test method for isEmptyInput() method
     */
    @Test
    public void testIsEmptyInput() {
        input.setCurrentInput("test");
        assertFalse(input.isEmptyInput());
        input.setCurrentInput("");
        assertTrue(input.isEmptyInput());
    }

    /**
     * Test method for isValidInput() method
     */
    @Test
    public void testIsValidInput() {
        input.setCurrentInput("wev=WNPQWDAS.aasdqw");
        assertFalse(input.isValidInput());
        input.setCurrentInput("m0-n9");
        assertFalse(input.isValidInput());
        input.setCurrentInput("a1-a2");
        assertTrue(input.isValidInput());
        input.setCurrentInput("a1-a2Q");
        assertTrue(input.isValidInput());
        input.setCurrentInput("a1-a2R");
        assertTrue(input.isValidInput());
    }

    /**
     * Test method for commandHandler() method.
     */
    @Test
    public void testCommandHandler() throws InterruptedException
    {
        System.setIn( new ByteArrayInputStream( "a2-a6\na2-a4\nundo 1".getBytes() ) );
        Scanner testScanner = new Scanner( System.in );
        Game.currentMatch = new Match( new Player( false, true ), new Player( true, true ) );
        Game.currentMatch.getInput().setScanner( testScanner );
        Thread runThread = new Thread( new Runnable() {
            @Override
            public void run() {
                Game.currentMatch.run();
            }
        } );
        runThread.start();
        Thread.sleep(3000);
        Game.currentMatch.active = false;
        assertFalse( Game.currentMatch.getRedoableMoves().isEmpty() );
    }


    /**
     * Test method for matchStart() method
     */
    @Test
    public void testHumanMatchStart() throws InterruptedException
    {
        ConsoleInput input = new ConsoleInput();
        System.setIn( new ByteArrayInputStream( "1\nn".getBytes() ) );
        Scanner testScanner = new Scanner( System.in );
        input.setScanner( testScanner );
        Thread runThread = new Thread( new Runnable() {
            @Override
            public void run() {
                input.matchStart();
            }
        } );
        runThread.start();
        Thread.sleep(3000);
        assertTrue( Game.currentMatch.active );
    }

    /**
     * Test method for computerMatchStart() method
     */
    @Test
    public void testAIMatchStart() throws InterruptedException
    {
        ConsoleInput input = new ConsoleInput();
        System.setIn( new ByteArrayInputStream( "2\n2\nn".getBytes() ) );
        input.setScanner( new Scanner( System.in ) );
        Thread runThread = new Thread( new Runnable() {
            @Override
            public void run() {
                input.matchStart();
            }
        } );
        runThread.start();
        Thread.sleep(3000);
        assertTrue( Game.currentMatch.active );
    }

}