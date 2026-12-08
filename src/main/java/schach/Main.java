package schach;

import javafx.application.Application;
import schach.controller.ConsoleInput;
import schach.game.Game;
import schach.game.Match;
import schach.game.Player;

/**
 * The main class which verifies the given arguments and either launches the GUI or console end.
 *
 *
 * @author Gruppe 18
 *
 */
public class Main
{


    /**
     * Main method which starts the game with or without GUI
     *
     * @param args arguments
     */
    public static void main( String[] args )
    {
        for ( String s : args )
        {
            if ( s.equals("--no-gui") ) {
                Game.useGUI = false;
            }
            else if ( s.equals("--simple") ) {
                Game.useGUI = false;
                Game.currentMatch = new Match(
                        new Player( Util.WHITE, true ),
                        new Player( Util.BLACK, true ) );
                Game.currentMatch.getInput().play(Game.currentMatch);
                return;
            }
        }
        if ( Game.useGUI )
        {
            Game.useClocks = false;
            Application.launch(ChessApplication.class, args);
        }
        else { new ConsoleInput().matchStart(); }
    }

}
