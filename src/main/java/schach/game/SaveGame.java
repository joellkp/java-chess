package schach.game;

import schach.Util;

import java.io.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * A save game class which handles writing and loading savegame files for a match.
 * In order to create a savegame file it only requires to call the constructor.
 * To load a match it requires to run the static method load and giving the file name.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class SaveGame
{

    private final String filePath;
    private final String date;
    private final Match match;
    public static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH-mm-ss");

    /**
     * Constructor for save game which saves the given match to a file.
     *
     * @param match the match to be saved
     */
    public SaveGame( Match match )
    {
        LocalDateTime current = LocalDateTime.now();
        this.date = dateFormatter.format(current);
        String fileName = "savegame_" + this.date + "_" + timeFormatter.format(LocalTime.now());
        this.filePath = "savegame" + File.separator + fileName;
        this.match = match;
        save();
    }

    /**
     * Writes the save file of the match.
     */
    public void save()
    {
        try ( BufferedWriter fileWriter = new BufferedWriter( new FileWriter( this.filePath + ".savegame" ) ) )
        {
            fileWriter.write("date: " + this.date);
            fileWriter.newLine();
            fileWriter.write("players: playerOne[" + match.getPlayerOne().isColor() + "," + match.getPlayerOne().isHuman()
                    + "];playerTwo[" + match.getPlayerTwo().isColor() + "," + match.getPlayerTwo().isHuman() + "]");
            fileWriter.newLine();
            fileWriter.write("match: turn[" + (match.getTurn() == match.getPlayerOne() ? "1" : "2")
                    + "];status[" + match.getStatus() + "];clocks[" + ( Game.useClocks ? "1" : "0" ) + "]");
            if ( Game.useClocks )
            {
                fileWriter.newLine();
                fileWriter.write("clocks: [" + match.getPlayerOne().getChessClock().getTimeString()
                        + "];[" + match.getPlayerTwo().getChessClock().getTimeString() + "]");
            }
            fileWriter.newLine();
            fileWriter.write("---");
            for ( Move move : match.getHistory() )
            {
                fileWriter.newLine();
                fileWriter.write(Util.moveToInput(move));
            }
        }
        catch ( IOException ignored ) { }
    }

    /**
     * Loads a match from a filename.
     *
     * @param fileName the savegame file name
     */
    public static void load( String fileName )
    {
        try ( BufferedReader fileReader = new BufferedReader( new FileReader( "savegame" + File.separator + fileName ) ) )
        {
            fileReader.readLine();
            String[] playersLine = fileReader.readLine().split(" ")[1].split( ";" );
            Game.currentMatch = new Match( new Player( playersLine[0] ), new Player( playersLine[1] ) );
            String matchLine = fileReader.readLine();
            Game.currentMatch.setStatus( matchLine.charAt(22) );
            if ( matchLine.charAt(32) == '1')
            {
                Game.useClocks = true;
                String clocks = fileReader.readLine();
                Game.currentMatch.getPlayerOne().setChessClock( new ChessClock( Integer.parseInt( clocks.substring( 9, 11 ) ),
                        Integer.parseInt( clocks.substring( 12, 14 )  ) ) );
                Game.currentMatch.getPlayerTwo().setChessClock( new ChessClock( Integer.parseInt( clocks.substring( 17, 19 ) ),
                        Integer.parseInt( clocks.substring( 20, 22 ) ) ) );
            } else { Game.useClocks = false; }


            fileReader.readLine();
            String line = fileReader.readLine();
            while ( line != null )
            {
                Move move = Util.stringToMove(line, Board.SQUARES, Game.currentMatch.getTurn().isColor());
                Game.currentMatch.moveHandler( move, false );
                Game.currentMatch.swapTurn();
                line = fileReader.readLine();
            }

        }
        catch ( IOException ignored ) { }
    }
}
