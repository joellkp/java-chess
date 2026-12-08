package schach.game;

import schach.pieces.Piece;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * The game class which contains information about the settings, the current match and if the GUI is used.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class Game
{

    public static Match currentMatch;
    public static boolean useGUI = true;
    public static boolean useClocks = false;

    public static boolean settingRotateBoard = true;
    public static boolean settingShowCheck = true;
    public static boolean settingHighlightSquares = true;
    public static boolean settingSelectOnePiece = false;
    public static ResourceBundle languagePack = ResourceBundle.getBundle("language.MessagesBundle", new Locale("en", "US"));


    /**
     * Resets everything to default.
     */
    public static void reset()
    {
        if ( currentMatch != null) {
            if ( currentMatch.getPlayerOne() != null && currentMatch.getPlayerOne().getChessClock() != null )
            {
                currentMatch.getPlayerOne().getChessClock().stop();
            }
            if ( currentMatch.getPlayerTwo() != null && currentMatch.getPlayerTwo().getChessClock() != null )
            {
                currentMatch.getPlayerOne().getChessClock().stop();
            }
            currentMatch = null;
        }
        useClocks = false;
        Board.reset();
        Move.enPassanteSquareSimulation = null;
        Piece.move = null;
        Piece.squares = null;
    }

}
