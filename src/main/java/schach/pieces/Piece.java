package schach.pieces;

import schach.game.Move;
import schach.game.Square;

import java.util.ArrayList;
import java.util.List;

/**
 * The abstract piece class which inherits to the other pieces subclasses and contains classes to check certain pieces behaviours.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public abstract class Piece
{

    private Square square; // position
    private boolean color = false; // false = white, true = black
    private boolean moved = false;
    public static Move move;
    public static Square[][] squares;

    /**
     * Default constructor of a piece.
     */
    public Piece() { }

    /**
     * Constructor for Piece.
     *
     * @param square position of the piece
     * @param color color of the piece
     */
    public Piece( Square square, boolean color )
    {
        this.square = square;
        this.color = color;
    }

    /**
     * Abstract method for the validation method for each sub class. Needs to be overwritten with each piece's
     * conditions of a valid move.
     *
     * @return true if move is valid
     */
    public abstract boolean validMove();

    /**
     * Checks if there are pieces on the way of the move.
     *
     * @return false if empty
     */
    public boolean isBlocked()
    {
        int moveX = move.getEndPoint().getX() - move.getStartPoint().getX();
        int moveY = move.getEndPoint().getY() - move.getStartPoint().getY();

        moveX = moveX == 0 ? 0 : moveX / Math.abs(moveX);
        moveY = moveY == 0 ? 0 : moveY / Math.abs(moveY);

        for ( int i = Math.abs(move.getEndPoint().getX() - move.getStartPoint().getX() == 0 ? move.getEndPoint().getY()
                - move.getStartPoint().getY() : move.getEndPoint().getX() - move.getStartPoint().getX() ) - 1; i != 0; i-- )
        {
            if ( !squares[move.getStartPoint().getX() + moveX][move.getStartPoint().getY() + moveY].isEmpty() )
            {
                return true;
            }
            else
            {
                moveX += Integer.compare(moveX, 0);
                moveY += Integer.compare(moveY, 0);
            }
        }
        return false;
    }

    /**
     * Creates a list with the squares which are movable for the piece.
     *
     * @param squares the board to receive the movable fields
     * @return the list of the movable squares
     */
    public List<Square> getMovableFields( Square[][] squares )
    {
        Move oMove = move;
        List<Square> movableFields = new ArrayList<>();
        for ( Square[] square : squares )
        {
            for ( Square sq : square )
            {
                if ( new Move( color, this.square, sq ).isAllowed( squares, true) )
                    movableFields.add( sq );
            }
        }

        move = oMove;
        return movableFields;
    }

    /**
     * Creates a list with the moves which are possible for the piece.
     *
     * @return the list of the possible moves
     */
    public List<Move> getMoves()
    {
        Move oMove = move;
        List<Move> moves = new ArrayList<>();

        for ( Square[] square : squares )
        {
            for ( Square sq : square )
            {
                Move m = new Move( color, this.square, sq );
                if ( m.isAllowed(squares, true) )
                    moves.add(m);
            }
        }

        move = oMove;
        return moves;
    }

    /**
     * Creates a copy of a piece according to it's subclass.
     *
     * @param square the square of the piece
     * @param color the color of the piece
     * @return the copied piece
     */
    public Piece createCopy( Square square, boolean color )
    {
        Piece copy;

        if ( this instanceof Bishop ) { copy = new Bishop( square, color ); }
        else if ( this instanceof King ) { copy = new King( square, color ); }
        else if ( this instanceof Knight ) { copy = new Knight( square, color ); }
        else if ( this instanceof Pawn ) { copy = new Pawn( square, color ); }
        else if ( this instanceof Queen ) { copy = new Queen( square, color ); }
        else { copy = new Rook( square, color ); }

        if ( this.hasMoved() )
            copy.setMoved(true);

        copy.moved = this.moved;
        return copy;
    }

    /**
     * Gives a piece a value for the AI
     *
     * @return the value of the piece
     */
    public int getValue()
    {
        if ( this instanceof Bishop ) { return 1; }
        else if ( this instanceof King ) { return 3; }
        else if ( this instanceof Knight ) { return 1; }
        else if ( this instanceof Pawn ) { return 0; }
        else if ( this instanceof Queen ) { return 2; }
        else { return 1; }
    }

    /**
     * Checks if piece has moved yet.
     *
     * @return moved if piece has moved
     */
    public boolean hasMoved()
    {
        return moved;
    }

    /**
     * Set piece to moved when it gets moved.
     *
     * @param moved if the piece has moved
     */
    public void setMoved( boolean moved )
    {
        this.moved = moved;
    }

    public Square getSquare()
    {
        return square;
    }

    public void setSquare( Square square )
    {
        this.square = square;
    }

    /**
     * Checks with color a piece has.
     *
     * @return color if piece is black
     */
    public boolean isColor()
    {
        return color;
    }

    /**
     * Setter for color.
     *
     * @param color color of the piece
     */
    public void setColor( boolean color )
    {
        this.color = color;
    }
}
