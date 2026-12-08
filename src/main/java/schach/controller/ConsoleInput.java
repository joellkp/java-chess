package schach.controller;

import schach.Util;

import schach.game.Game;
import schach.game.Match;
import schach.game.Player;
import schach.game.SaveGame;
import schach.game.ChessClock;
import schach.game.Move;
import schach.game.Board;
import schach.view.ConsoleDisplay;

import java.util.Scanner;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;


/**
 * The controller class which awaits and receives console inputs and handles them.
 * This class includes methods to verify inputs and moves as well.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class ConsoleInput
{

    // Scanner to receive inputs
    private Scanner scanner = new Scanner( System.in );
    // static field for current Input
    private String currentInput = "";
    private boolean returnToMenu;
    // Command List
    public static Map<String, Command> commands = new HashMap<>();
    public static final List<Character> charList = new ArrayList<>();
    static
    {
        charList.add( 'Q' );
        charList.add( 'R' );
        charList.add( 'B' );
        charList.add( 'K' );
        commands.put( "beaten", ConsoleDisplay::beaten ); // "beaten"
        commands.put( "history", ConsoleDisplay::history ); // "history"
        commands.put( "undo", ConsoleDisplay::undo ); // "undo [AMOUNT]"
        commands.put( "redo", ConsoleDisplay::redo ); // "redo [AMOUNT]"
        commands.put( "time", ConsoleDisplay::time ); // "time"
        commands.put( "save", ConsoleDisplay::save ); // "save"
        commands.put( "end", ConsoleDisplay::end ); // "end"
        commands.put( "language", ConsoleDisplay::language ); // "language [LANGUAGE]"
    }

    /**
     * Starts the match.
     * Waits for input "Y" to start the match or for input "N" to exit.
     */
    public void matchStart()
    {
        play(null);
    }

    /** Reuse one input stream across games, including a return from the simple console mode. */
    public void play(Match first) {
        Match next = first;
        while (true) {
            if (next == null) {
                try {
                    chooseMatch();
                } catch (java.util.NoSuchElementException eof) {
                    if (scanner.hasNextLine()) throw eof;
                    Game.reset();
                    return;
                }
                next = Game.currentMatch;
            }
            next.getInput().setScanner(scanner);
            next.run();
            if (!next.getInput().returnToMenu) return;
            Game.reset();
            next = null;
        }
    }

    public void endMatch() {
        returnToMenu = true;
        Game.currentMatch.close();
    }

    private void chooseMatch() {
        System.out.println( Game.languagePack.getString( "chooseMode" ) + "\n"
                + Game.languagePack.getString( "chooseModeOne" ) + "\n"
                + Game.languagePack.getString( "chooseModeTwo" ) + "\n"
                + Game.languagePack.getString( "chooseModeThree" ) );
        do { currentInput = scanner.nextLine(); }
        while ( currentInput == null || !(currentInput.equals( "1" ) || currentInput.equals( "2" ) || currentInput.equals( "3" ) ) );

        if ( currentInput.equals( "1" ) )
        {
            Game.currentMatch = new Match(
                    new Player( Util.WHITE, true ),
                    new Player( Util.BLACK, true ) );
            setUpClocks();
        }
        else if ( currentInput.equals( "2" ) )
        {
            computerMatchStart();
            setUpClocks();
        }
        else
        {
            System.out.println( Game.languagePack.getString( "enterFileName" ) );
            do
            {
                currentInput = scanner.nextLine();
                String fileName = currentInput + ".savegame";
                try {
                    SaveGame.load(SaveGame.DIRECTORY.resolve(fileName));
                    break;
                } catch (java.io.IOException e) {
                    System.err.println(e.getMessage());
                }
            }
            while (true);
        }

        this.currentInput = null;
    }

    /**
     * Sets up a game vs the AI in the console.
     */
    public void computerMatchStart()
    {
        currentInput = null;
        System.out.println( Game.languagePack.getString( "chooseColor" ) + "\n"
                + Game.languagePack.getString( "chooseColorOne" ) + "\n"
                + Game.languagePack.getString( "chooseColorTwo" ) );
        do { currentInput = scanner.nextLine(); }
        while ( currentInput == null || !(currentInput.equals( "1" ) || currentInput.equals( "2" ) ) );

        if ( currentInput.equals( "1" ) )
        {
            Game.currentMatch = new Match(
                    new Player( Util.WHITE, true ),
                    new Player( Util.BLACK, false ) );
        }
        else {
            Game.currentMatch = new Match(
                    new Player( Util.BLACK, true ),
                    new Player( Util.WHITE, false ) );
        }
    }

    /**
     * Method which sets up the clocks for starting a new match in the console.
     */
    public void setUpClocks()
    {
        System.out.println( Game.languagePack.getString( "clocks" ) + "\n"
                + Game.languagePack.getString( "yes" ) + "\n"
                + Game.languagePack.getString( "no" ) );
        do { currentInput = scanner.nextLine(); }
        while ( currentInput == null || !(currentInput.equals( "y" ) || currentInput.equals( "n" ) ) );

        if ( currentInput.equals( "y" ) )
        {
            Game.useClocks = true;
            System.out.println( Game.languagePack.getString( "enterClockDuration" )
                    + " " + Game.languagePack.getString( "playerOne" ) + " [mm:ss]:" );
            giveClock( Game.currentMatch.getPlayerOne() );
            System.out.println( Game.languagePack.getString( "enterClockDuration" )
                    + " " + Game.languagePack.getString( "playerTwo" ) + " [mm:ss]:" );
            giveClock( Game.currentMatch.getPlayerTwo() );
        }
    }

    /**
     * Gives a player a chessclock by asking for a duration in the console in the format of mm:ss .
     *
     * @param player the player of the chessclock
     */
    public void giveClock( Player player )
    {
        currentInput = null;
        do { currentInput = scanner.nextLine(); }
        while ( !( currentInput.length() == 5
                && Character.isDigit( currentInput.charAt(0) )
                && Character.isDigit( currentInput.charAt(1) )
                && currentInput.charAt( 2 ) == ':'
                && Character.isDigit( currentInput.charAt(3) )
                && Character.isDigit( currentInput.charAt(4) ) ) );

        String[] times = currentInput.split( ":" );
        player.setChessClock( new ChessClock( Integer.parseInt( times[0] ), Integer.parseInt( times[1] ) ) );
    }



    /**
     * Waits for input when the game is running.
     */
    public boolean awaitInput() {
        while (Game.currentMatch.isActive() && Game.currentMatch.getTurn().isHuman()) {
            if (!scanner.hasNextLine()) {
                Game.currentMatch.close();
                return false;
            }
            currentInput = scanner.nextLine();
            if (!Game.currentMatch.isActive()) return false;
            if (!isEmptyInput() && isValidInput() && commandHandler()) return true;
        }
        // Undo or redo may have handed the turn back to the computer.
        return false;
    }

    /**
     * Processes all input commands.
     * If move not allowed, console outputs "!Move not allowed".
     * If move is allowed, console outputs the move.
     * If input is "beaten", console outputs the beaten list.
     * If input is "end", game exits.
     * If input is "history", console outputs the history list.
     *
     * @return true if command is valid, else false
     */
    public boolean commandHandler()
    {
        String s = this.currentInput;

        if ( s.contains("-") )
        {
            Move move = Util.stringToMove(s, Board.SQUARES, Game.currentMatch.getTurn().isColor());

            if ( Game.currentMatch.moveHandler( move, false ) ) { return true; }
            else { System.out.println("!" + Game.languagePack.getString( "moveNotAllowed" ) ); }
        }
        else
        {
            try { commands.get(currentInput.split( " " )[0]).execute(); }
            catch (Exception ignored) { System.out.println( Game.languagePack.getString( "invalidInput" ) ); }
        }

        return false;
    }

    /**
     * Checks if input is no empty string
     *
     * @return true if input is empty
     */
    public boolean isEmptyInput()
    {
        if ( currentInput.equals("") || currentInput.equals(" ") )
        {
            System.out.println("!" + Game.languagePack.getString( "invalidMove" ) );
            return true;
        }
        else { return false; }
    }

    /**
     * Checks input for right syntax.
     * If the syntax is invalid, console outputs "!Invalid move".
     *
     * @return true if syntax is correct
     */
    public boolean isValidInput()
    {
        try {
            if ( isCommand( currentInput ) || isMove() ) { return true; }
        }
        catch (Throwable ignored) { }

        System.out.println("!" + Game.languagePack.getString( "invalidMove" ) );
        return false;
    }

    /**
     * Checks if the current input is a valid command.
     *
     * @param input the current input
     * @return true if currentInput is a command
     */
    public boolean isCommand( String input )
    {
        try { return commands.containsKey( input.split(" ")[0] ); }
        catch (Throwable ignored) { return false; }
    }

    /**
     * Checks if the current input is a valid move.
     *
     * @return true if currentInput is a move
     */
    public boolean isMove()
    {
        try
        {
            return Util.isValidChar( currentInput.charAt(0) )
                    && Util.isValidChar( currentInput.charAt(3) )
                    && Util.isValidNum( currentInput.charAt(1) )
                    && Util.isValidNum( currentInput.charAt(4) )
                    && currentInput.charAt(2) == '-'
                    && ( currentInput.length() == 5 || currentInput.length() == 6 && charList.contains( currentInput.charAt(5) ) );
        }
        catch (Throwable ignored) { return false; }
    }

    /**
     * Getter for the current input.
     *
     * @return the current input
     */
    public String getCurrentInput()
    {
        return currentInput;
    }

    /**
     * Setter for the current input to manipulate (AI purposes).
     *
     * @param currentInput sets the current input
     */
    public void setCurrentInput( String currentInput )
    {
        this.currentInput = currentInput;
    }

    /**
     * Setter for the scanner.
     *
     * @param scanner the scanner object
     */
    public void setScanner( Scanner scanner )
    {
        this.scanner = scanner;
    }
}
