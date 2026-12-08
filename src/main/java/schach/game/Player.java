package schach.game;

import schach.Util;
import schach.pieces.Piece;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The player class which contains information about a player.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class Player
{

    private boolean color; // false = white, true = black
    private boolean human;
    private ChessClock chessClock = null;

    /**
     * Constructor for Player.
     *
     * @param color color of the player
     * @param human true if player is human
     */
    public Player( boolean color, boolean human )
    {
        this.color = color;
        this.human = human;
    }

    /**
     * Constructor for a player with a given string ( format "playerXXX[color,human]")
     *
     * @param info the info string about player
     */
    public Player( String info )
    {
        String[] attributes = info.substring(10, info.length() - 1).split(",");
        this.color = Boolean.parseBoolean(attributes[0]);
        this.human = Boolean.parseBoolean(attributes[1]);
    }

    /**
     * Receives a list of all possible moves for the AI.
     *
     * @return List of all possible moves
     */
    public List<Move> getPossibleMoves()
    {
        Piece.squares = Board.SQUARES;
        List<Piece> pieces = color ? Board.BLACK_PIECES : Board.WHITE_PIECES;
        List<Move> possibleMoves = new ArrayList<>();

        for ( Piece p : pieces ) { possibleMoves.addAll( p.getMoves() ); }
        return possibleMoves;
    }

    /**
     * Gives a priority value to every move.
     *
     * @param moves The moves to receive a priority value
     * @return a list which contains list for all priorities
     */
    public List<List<Move>> givePriority( List<Move> moves )
    {
        List<List<Move>> priorityLists = new ArrayList<>();

        for ( int i = 0; i < 20; i++ )
        {
            List<Move> aList = new ArrayList<>();
            priorityLists.add( aList );
        }
        for ( Move m : moves ) { priorityLists.get(Math.max(0, Math.min(priorityLists.size() - 1, m.getPriority(this)))).add( m ); }

        return priorityLists;
    }

    /**
     * Chooses which move has the highest priority. If multiple have the same priority choose a random one.
     */
    public void makeMove()
    {
        List<List<Move>> priorityLists = givePriority(getPossibleMoves());
        for ( List<Move> priorityList : priorityLists )
        {
            if (!priorityList.isEmpty())
            {
                try
                {
                    if (priorityList.size() == 1)
                    {
                        Game.currentMatch.moveHandler( priorityList.get(0), true );
                        Game.currentMatch.getInput().setCurrentInput(Util.moveToInput(priorityList.get(0)));
                    }
                    else
                    {
                        int randomNumber = new Random().nextInt(priorityList.size());
                        Game.currentMatch.moveHandler( priorityList.get(randomNumber), true );
                        Game.currentMatch.getInput().setCurrentInput( Util.moveToInput(priorityList.get(randomNumber)) );
                    }
                    break;
                }
                catch (Throwable ignored) { }
            }
        }
    }

    /**
     * Retrieve all pieces belonging to the player which are threatened by the opponent and not protected.
     * If a piece of your own can move onto another piece of your own its protected.
     *
     * @param squares The squares of a board
     * @return a list of all threatened and not protected pieces
     */
    public List<Piece> getThreatenedNoProtectedPieces( Square[][] squares )
    {
        Square[][] squareCopy = squares;
        Square[][] sqs = Piece.squares;
        Piece.squares = squareCopy;
        List<Piece> threatenedPieces = new ArrayList<>();
        List<Piece> pieces = new ArrayList<>();
        Board.addPieces(squares, pieces, color);
        List<Piece> opponentPieces = new ArrayList<>();
        Board.addPieces(squares, opponentPieces, !color);
        for ( Piece p : pieces )
        {
            if ( p.getSquare().isThreatened(squares, opponentPieces, true) )
            {
                List<Piece> ownPieces = new ArrayList<>(pieces);
                ownPieces.remove( p );
                if ( !p.getSquare().isThreatened(squares, ownPieces, true) )
                    threatenedPieces.add(p);
            }
        }

        Piece.squares = sqs;
        return threatenedPieces;
    }

    /**
     * Checks the color of the player.
     *
     * @return true if player is black
     */
    public boolean isColor()
    {
        return color;
    }

    /**
     * Setter for the color.
     *
     * @param color true if player is black
     */
    public void setColor( boolean color )
    {
        this.color = color;
    }

    /**
     * Checks if player is human.
     *
     * @return human if player is human
     */
    public boolean isHuman()
    {
        return human;
    }

    /**
     * Setter to set a player human
     *
     * @param human true if player is human
     */
    public void setHuman( boolean human )
    {
        this.human = human;
    }

    public ChessClock getChessClock() {
        return chessClock;
    }

    public void setChessClock(ChessClock chessClock) {
        this.chessClock = chessClock;
    }
}
