package schach.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Scanner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import schach.game.Game;
import schach.game.Match;
import schach.game.Player;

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
    public void testCommandHandler() {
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
    public void endReturnsToTheSameMenuAndConsumesEofSafely() {
        Game.useGUI = false;
        ConsoleInput menu = new ConsoleInput();
        menu.setScanner(new Scanner("1\ny\n00:30\n00:30\ne2-e4\nend\n1\nn\ng2-g4"));
        menu.matchStart();
        assertNotNull(Game.currentMatch);
        assertEquals(1, Game.currentMatch.getHistory().size());
        assertEquals(
                "g2-g4", schach.Util.moveToInput(Game.currentMatch.getHistory().get(0)));
        menu.setScanner(new Scanner("1\nn\ne2-e4\nend"));
        menu.matchStart();
        assertNull(Game.currentMatch);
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
