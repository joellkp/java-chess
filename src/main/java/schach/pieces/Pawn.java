package schach.pieces;

import schach.game.Board;
import schach.game.Square;

/**
 * The pawn subclass which contains information about the pawn's behaviour.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class Pawn extends Piece
{

    /**
     * Constructor for Pawn.
     *
     * @param square the square position
     * @param color color of the piece
     */
    public Pawn( Square square, boolean color )
    {
        super( square, color );
    }

    /**
     * Checks if move is valid.
     *
     * @return true if move is valid
     */
    @Override
    public boolean validMove()
    {
        return !isColor() && isValidWhite() || isColor() && isValidBlack();
    }

    /**
     * Checks if move is valid for white piece.
     *
     * @return true if move is valid
     */
    public boolean isValidWhite()
    {
        if ( move.getEndPoint().getY() == 7 )
            move.setType(2);

        return hasNotMovedWhite() || moveForwardWhite() || moveDiagonalWhite() || enPassanteWhite();
    }

    /**
     * Checks if white piece has not moved yet.
     *
     * @return true if piece hasn't moved yet
     */
    public boolean hasNotMovedWhite()
    {
        if ( !hasMoved()
                && move.getStartPoint().getX() == move.getEndPoint().getX()
                && ( move.getEndPoint().getY() - move.getStartPoint().getY() == 2
                && squares[move.getStartPoint().getX()][move.getStartPoint().getY()+1].isEmpty()
                || move.getEndPoint().getY() - move.getStartPoint().getY() == 1 )
                && move.getEndPoint().isEmpty() )
        {
            if ( move.getEndPoint().getY() - move.getStartPoint().getY() == 2 )
                move.setType( 5 );
            return true;
        }
        return false;
    }

    /**
     * Checks if forward move for white piece is valid.
     *
     * @return true if move is valid
     */
    public boolean moveForwardWhite()
    {
        return hasMoved()
                && move.getStartPoint().getX() == move.getEndPoint().getX()
                && (move.getEndPoint().getY() - move.getStartPoint().getY()) == 1
                && move.getEndPoint().isEmpty();
    }

    /**
     * Checks if vertical move for white piece is valid.
     *
     * @return true if move is valid
     */
    public boolean moveDiagonalWhite()
    {
        return Math.abs( move.getStartPoint().getX() - move.getEndPoint().getX() ) == 1
                && move.getEndPoint().getY() - move.getStartPoint().getY() == 1
                && !move.getEndPoint().isEmpty()
                && move.getStartPoint().getPiece().isColor() != move.getEndPoint().getPiece().isColor();
    }

    /**
     * Checks if en Passante move for white piece is valid.
     *
     * @return true if move is valid
     */
    public boolean enPassanteWhite()
    {
        if ( Board.enPassanteSquare != null
                && Math.abs(move.getStartPoint().getX() - move.getEndPoint().getX()) == 1
                && move.getEndPoint().getY() - move.getStartPoint().getY() == 1
                && move.getEndPoint().getX() == Board.enPassanteSquare.getX()
                && move.getEndPoint().getY() == Board.enPassanteSquare.getY()
                && move.isPlayerColor() != squares[Board.enPassanteSquare.getX()][Board.enPassanteSquare.getY() - 1].getPiece().isColor() )
        {
            move.setType(1);
            return true;
        }
        else { return false; }
    }

    /**
     * Checks if move is valid for black piece.
     *
     * @return true if move is valid
     */
    public boolean isValidBlack()
    {
        if ( move.getEndPoint().getY() == 0 )
            move.setType(2);

        return hasNotMovedBlack() || moveForwardBlack() || moveDiagonalBlack() || enPassanteBlack();
    }

    /**
     * Checks if black piece has not moved yet.
     *
     * @return true if piece has not moved
     */
    public boolean hasNotMovedBlack()
    {
        if ( !hasMoved()
                && move.getStartPoint().getX() == move.getEndPoint().getX()
                && (move.getStartPoint().getY() - move.getEndPoint().getY() == 2
                && squares[move.getStartPoint().getX()][move.getStartPoint().getY()-1].isEmpty()
                || move.getStartPoint().getY() - move.getEndPoint().getY() == 1)
                && move.getEndPoint().isEmpty() )
        {
            if ( move.getStartPoint().getY() - move.getEndPoint().getY() == 2)
                move.setType( 5 );

            return true;
        }
        else { return false; }
    }

    /**
     * Checks if forward move for black piece is valid.
     *
     * @return true if move is valid
     */
    public boolean moveForwardBlack()
    {
        return hasMoved()
                && move.getStartPoint().getX() == move.getEndPoint().getX()
                && (move.getStartPoint().getY() - move.getEndPoint().getY()) == 1
                && move.getEndPoint().isEmpty();
    }

    /**
     * Checks if vertical move for black piece is valid.
     *
     * @return true if move is valid
     */
    public boolean moveDiagonalBlack() {
        return Math.abs(move.getStartPoint().getX() - move.getEndPoint().getX()) == 1
                && move.getStartPoint().getY() - move.getEndPoint().getY() == 1
                && !move.getEndPoint().isEmpty()
                && move.getStartPoint().getPiece().isColor() != move.getEndPoint().getPiece().isColor();
    }

    /**
     * Checks if en Passante move for black piece is valid.
     *
     * @return true if move is valid
     */
    public boolean enPassanteBlack()
    {
        if ( Board.enPassanteSquare != null
                && Math.abs(move.getStartPoint().getX() - move.getEndPoint().getX()) == 1
                && move.getStartPoint().getY() - move.getEndPoint().getY() == 1
                && move.getEndPoint().getX() == Board.enPassanteSquare.getX()
                && move.getEndPoint().getY() == Board.enPassanteSquare.getY()
                && move.isPlayerColor() != squares[Board.enPassanteSquare.getX()][Board.enPassanteSquare.getY() + 1].getPiece().isColor() )
        {
            move.setType(1);
            return true;
        }
        else { return false; }
    }
}
