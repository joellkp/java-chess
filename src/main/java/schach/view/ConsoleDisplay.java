package schach.view;

import schach.Util;
import schach.controller.ConsoleInput;

import schach.game.Board;
import schach.game.Game;
import schach.game.Square;
import schach.game.Move;
import schach.game.GUIMatchModel;
import schach.game.SaveGame;

import schach.pieces.Queen;
import schach.pieces.Pawn;
import schach.pieces.King;
import schach.pieces.Piece;
import schach.pieces.Bishop;
import schach.pieces.Knight;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * The display class to display a match in the console.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class ConsoleDisplay
{

    /**
     * Displays the board and pieces in the console.
     *
     * @param squares the squares of the board to be displayed
     */
    public static void displayBoard( Square[][] squares )
    {
        for (int y = squares.length-1; y >= 0; y-- )
        {
            System.out.print( y + 1 + "  " );
            for ( int x = 0; x < squares[y].length; x++ )
            {
                if ( x != 7 )
                {
                    System.out.print( squares[x][y].isEmpty()? "  " : getPieceChar(squares[x][y].getPiece()) + " " );
                }
                else
                {
                    System.out.println( squares[x][y].isEmpty()? "  " : getPieceChar(squares[x][y].getPiece()) + " " );
                }
            }
        }
        System.out.println( "   a b c d e f g h" );
    }

    /**
     * Displays a message which player's turn of current match it is.
     */
    public static void displayTurnMessage()
    {
        System.out.println( Game.languagePack.getString( "turnMessage" )
                + Game.languagePack.getString( Util.booleanToColorString( Game.currentMatch.getTurn().isColor() ) ) );
    }

    /**
     * Outputs the beaten list with the beaten pieces of the current match.
     */
    public static void beaten()
    {
        if ( Board.BEATEN_PIECES.size() > 0 )
        {
            for ( Piece piece: Board.BEATEN_PIECES )
            {
                System.out.print( getPieceChar( piece ) + " " );
            }
            System.out.println( " " );
        }
    }

    /**
     * Outputs the move list with the moves of the current match in the right order.
     */
    public static void history()
    {
        if ( Game.currentMatch.getHistory().size() > 0 )
        {
            int i = 1;
            for ( Move move : Game.currentMatch.getHistory() )
            {
                System.out.println( Game.languagePack.getString( "move" ) + " " + i + ": "
                        + Game.languagePack.getString( "player" ) + " "
                        + Game.languagePack.getString( Util.booleanToColorString( move.isPlayerColor() ) )
                        + " [" + Util.moveToInput( move ) + "]" );
                i++;
            }
        }
    }

    /**
     * Calls the undo method for each move to get undone and displays the board after undoing all.
     */
    public static void undo()
    {
        try
        {
            // get amount from string and check if it is correct input
            int amount = Integer.parseInt( Game.currentMatch.getInput().getCurrentInput().split(" ")[1] );
            if ( amount >= 1 && amount <= Game.currentMatch.getHistory().size() )
            {

                // create the a list of moves corresponding to the given amount by sub listing the match history
                List<Move> moveList = new ArrayList<>(Game.currentMatch.getHistory()
                        .subList( Game.currentMatch.getHistory().size() - amount, Game.currentMatch.getHistory().size()) );

                // undo moves in reversed order and swap turn after every move
                for ( int i = moveList.size() - 1; i >= 0; i-- )
                {
                    Move move = moveList.get(i);
                    move.undo( Board.SQUARES );
                    Game.currentMatch.getHistory().remove( move );
                    Game.currentMatch.getRedoableMoves().add( move );
                    Game.currentMatch.swapTurn();
                }
                if ( Game.useClocks ) { GUIMatchModel.swapClock(); }
                // display board after undoing moves
                displayBoard( Board.SQUARES );
                displayTurnMessage();
            }
            else
            {
                System.out.println( Game.languagePack.getString( "invalidAmount" ) + Game.currentMatch.getHistory().size() );
            }
        }
        catch ( Exception ignored ) { }
    }

    /**
     * Calls the undo method for each move to get undone and displays the board after undoing all.
     */
    public static void redo()
    {
        try
        {
            // get amount from string and check if it is correct input
            int amount = Integer.parseInt( Game.currentMatch.getInput().getCurrentInput().split(" ")[1] );
            if ( amount >= 1 && amount <= Game.currentMatch.getRedoableMoves().size() )
            {

                // create the a list of moves corresponding to the given amount by sub listing the match history
                List<Move> moveList = new ArrayList<>(Game.currentMatch.getRedoableMoves()
                        .subList( Game.currentMatch.getRedoableMoves().size() - amount, Game.currentMatch.getRedoableMoves().size()) );

                // undo moves in reversed order and swap turn after every move
                for ( int i = moveList.size() - 1; i >= 0; i-- )
                {
                    Move move = moveList.get(i);
                    move.execute( Board.SQUARES );
                    Game.currentMatch.getRedoableMoves().remove( move );
                    Game.currentMatch.getHistory().add( move );
                    Game.currentMatch.swapTurn();
                }
                if ( Game.useClocks ) { GUIMatchModel.swapClock(); }
                // display board after undoing moves
                displayBoard( Board.SQUARES );
                displayTurnMessage();
            }
            else
            {
                System.out.println( Game.languagePack.getString( "invalidAmount" ) + Game.currentMatch.getRedoableMoves().size() );
            }
        }
        catch ( Exception ignored ) { }
    }


    /**
     * Displays the current chessclock time of the player who's turn it is.
     */
    public static void time()
    {
        if ( Game.useClocks)
        {
            if ( Game.currentMatch.getTurn() == Game.currentMatch.getPlayerOne() )
            {
                System.out.println( Game.languagePack.getString( "timeLeft" ) + Game.currentMatch.getPlayerOne().getChessClock().getTimeString() );
            }
            else
            {
                System.out.println( Game.languagePack.getString( "timeLeft" ) + Game.currentMatch.getPlayerTwo().getChessClock().getTimeString() );
            }
        }
        else
        {
            System.out.println( Game.languagePack.getString( "clocksDisabled" ) );
        }
    }

    /**
     * Executes the language command and changes the game language.
     */
    public static void language()
    {
        String language = Game.currentMatch.getInput().getCurrentInput().split(" ")[1];
        if ( language != null && ( language.equalsIgnoreCase("German")
                || language.equalsIgnoreCase("English")
                || language.equalsIgnoreCase("Arabic") ) )
        {
            if ( language.equalsIgnoreCase("German") )
            {
                Game.languagePack = ResourceBundle.getBundle( "language.MessagesBundle", new Locale("de", "DE") );
            }
            else if ( language.equalsIgnoreCase("English") )
            {
                Game.languagePack = ResourceBundle.getBundle( "language.MessagesBundle", new Locale("en", "US") );
            }
            else
            {
                Game.languagePack = ResourceBundle.getBundle( "language.MessagesBundle", new Locale("ar", "AE") );
            }
        }
    }

    /**
     * Executes the save command and creates a savegame file.
     */
    public static void save()
    {
        if ( Game.currentMatch.active )
        {
            new SaveGame( Game.currentMatch );
            System.out.println( Game.languagePack.getString( "createdSaveGame" ) );
        }
        else { System.out.println( Game.languagePack.getString( "noGameRunning" ) ); }
    }

    /**
     * Executes the end command.
     */
    public static void end()
    {
        Game.reset();
        new ConsoleInput().matchStart();
    }

    /**
     * Displays the timer ended message.
     */
    public static void displayTimerEnd()
    {
        Game.currentMatch.getPlayerOne().getChessClock().stop();
        Game.currentMatch.getPlayerTwo().getChessClock().stop();
        System.out.println( Game.languagePack.getString( "timerEnded" )
                + Game.languagePack.getString( Util.booleanToColorString( Game.currentMatch.getTurn().isColor() ) ) );
    }

    /**
     * Displays a status message according to the match's status.
     *
     * @param status the status of the current match
     */
    public static void displayStatusMessage( int status )
    {
        String colorKey = Util.booleanToColorString( Game.currentMatch.getTurn().isColor() );
        switch ( status )
        {
            case 1:
                System.out.println( Game.languagePack.getString( "player" ) + " "
                        + Game.languagePack.getString( colorKey ) + " "
                        + Game.languagePack.getString( "check" ));
                break;
            case 2:
                System.out.println( Game.languagePack.getString( "player" ) + " "
                        + Game.languagePack.getString( colorKey ) + " "
                        + Game.languagePack.getString( "checkmate" ));
                break;
            case 3:
                System.out.println( Game.languagePack.getString( "draw" ) );
                break;
        }
    }

    /**
     * Getter method to get the right char of a piece.
     *
     * @param piece the piece
     * @return the char of the piece
     */
    public static char getPieceChar( Piece piece )
    {
        char ch;

        if ( piece instanceof Bishop ) {
            ch = 'B';
        } else if( piece instanceof King ) {
            ch = 'K';
        } else if( piece instanceof Knight ) {
            ch = 'N';
        } else if( piece instanceof Pawn ) {
            ch = 'P';
        } else if( piece instanceof Queen ) {
            ch = 'Q';
        } else {
            ch = 'R';
        }

        if ( piece.isColor() )
            ch = Character.toLowerCase(ch);

        return ch;
    }
}
