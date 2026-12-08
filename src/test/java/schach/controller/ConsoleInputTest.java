package schach.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.game.Game;
import schach.game.Match;
import schach.game.Player;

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
    public void testCommandHandler()
    {
        Game.currentMatch = new Match(new Player(false, true), new Player(true, true));
        Game.currentMatch.getInput().setScanner(new Scanner("a2-a6\na2-a4\nundo 1"));
        Game.currentMatch.run();
        assertEquals(1, Game.currentMatch.getRedoableMoves().size());
        assertTrue(Game.currentMatch.getHistory().isEmpty());
    }

    @Test
    public void twoHumanPlayersCanStartAndPlayFromTheSameInputStream() {
        ConsoleInput menu = new ConsoleInput();
        menu.setScanner(new Scanner("1\nn\ne2-e4\ne7-e5"));
        menu.matchStart();
        assertTrue(Game.currentMatch.getPlayerOne().isHuman());
        assertTrue(Game.currentMatch.getPlayerTwo().isHuman());
        assertEquals(2, Game.currentMatch.getHistory().size());
    }

    @Test
    public void computerCanOpenForWhite() {
        ConsoleInput menu = new ConsoleInput();
        menu.setScanner(new Scanner("2\n2\nn"));
        menu.matchStart();
        assertTrue(Game.currentMatch.getPlayerOne().isHuman());
        assertFalse(Game.currentMatch.getPlayerTwo().isHuman());
        assertEquals(1, Game.currentMatch.getHistory().size());
    }
}
