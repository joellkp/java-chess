package schach.game;

import schach.Util;
import schach.pieces.Bishop;
import schach.pieces.Pawn;
import schach.pieces.Piece;
import schach.pieces.Rook;
import schach.pieces.Knight;
import schach.pieces.Queen;
import schach.pieces.King;

import java.util.ArrayList;
import java.util.List;

/**
 * The board class which contains the game's squares and lists about the match's pieces.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class Board
{

    public static final Square[][] SQUARES = new Square[8][8];
    public static final List<Piece> WHITE_PIECES = new ArrayList<>();
    public static final List<Piece> BLACK_PIECES = new ArrayList<>();
    public static final List<Piece> BEATEN_PIECES = new ArrayList<>();
    public static final Piece WHITE_KING;
    public static final Piece BLACK_KING;
    public static Square enPassanteSquare;
    private final Square[][] squaresCopy = new Square[8][8];

    static
    {
        createSquares(); // Initialize the squares on the board
        WHITE_KING = new King( SQUARES[4][0], Util.WHITE );
        BLACK_KING = new King( SQUARES[4][7], Util.BLACK );
    }

    /**
     * Constructor for board class.
     * Only usage for creating simulation boards. Don't use it for the global board!
     */
    public Board() { }

    /**
     * Creates the game's public board.
     */
    public static void createBoard()
    {
        reset();
        createPieces();
        addPieces( SQUARES, WHITE_PIECES, Util.WHITE );
        addPieces( SQUARES, BLACK_PIECES, Util.BLACK );
    }

    /**
     * Creates board out of squares and sets it empty.
     */
    public static void createSquares()
    {
        for (int file = 0; file < SQUARES.length; file++) {
            for (int rank = 0; rank < SQUARES[file].length; rank++) {
                boolean dark = (file + rank) % 2 == 0;
                SQUARES[file][rank] = new Square(file, rank, dark);
            }
        }
    }

    /**
     * Creates pieces on board when game is starting.
     */
    public static void createPieces()
    {
        setUpSide(Util.WHITE, 0, 1, WHITE_KING);
        setUpSide(Util.BLACK, 7, 6, BLACK_KING);
    }

    private static void setUpSide(boolean color, int backRank, int pawnRank, Piece king) {
        for (Square[] file : SQUARES) {
            Square pawnSquare = file[pawnRank];
            pawnSquare.setPiece(new Pawn(pawnSquare, color));
        }
        place(new Rook(SQUARES[0][backRank], color));
        place(new Knight(SQUARES[1][backRank], color));
        place(new Bishop(SQUARES[2][backRank], color));
        place(new Queen(SQUARES[3][backRank], color));
        king.setSquare(SQUARES[4][backRank]);
        place(king);
        place(new Bishop(SQUARES[5][backRank], color));
        place(new Knight(SQUARES[6][backRank], color));
        place(new Rook(SQUARES[7][backRank], color));
    }

    private static void place(Piece piece) {
        piece.getSquare().setPiece(piece);
    }

    /**
     * Fills a list with the pieces of a chosen color in a chosen board.
     *
     * @param squares the chosen board
     * @param pieces the list to be filled
     * @param color the chosen color
     */
    public static void addPieces( Square[][] squares, List<Piece> pieces, boolean color )
    {
        for (int file = squares.length - 1; file >= 0; file--) {
            for (Square square : squares[file]) {
                if (square == null || square.isEmpty()) {
                    continue;
                }
                Piece piece = square.getPiece();
                if (piece != null && piece.isColor() == color) {
                    pieces.add(piece);
                }
            }
        }
    }

    /**
     * Creates a complete copy of the current match's board and creates new objects for each square and piece.
     */
    public void createBoardCopy()
    {
        createBoardCopy(SQUARES);
    }

    void createBoardCopy(Square[][] source) {
        for ( int x = 0; x < source.length; x++ ) {
            for ( int y = 0; y < source[x].length; y++ ) {
                squaresCopy[x][y] = new Square(source[x][y]);
            }
        }

    }

    /**
     * Method to get a certain king of a board
     *
     * @param color the color of the wanted king
     * @param squares the squares the king is in
     * @return the wanted king
     */
    public static Piece getKing( boolean color, Square[][] squares )
    {
        if ( Board.SQUARES == squares) { return color ? BLACK_KING : WHITE_KING; }
        try
        {
            for ( Square[] square : squares )
            {
                for ( Square sq : square )
                {
                    if ( !sq.isEmpty() && sq.getPiece() instanceof King && sq.getPiece().isColor() == color )
                        return sq.getPiece();
                }
            }
        }
        catch (Throwable ignored) { }
        return new King( SQUARES[0][0], Util.WHITE );
    }

    /**
     * Checks if a piece list contains a certain piece by his class which indicates that the piece is still on the board.
     *
     * @param color color of the piece
     * @param pieceClass the class of the piece
     * @return true if the list contains the piece
     */
    public static boolean listContains( boolean color, Class<?> pieceClass )
    {
        List<Piece> pieces = color ? BLACK_PIECES : WHITE_PIECES;
        for ( Piece p : pieces )
        {
            if ( p.getClass().equals(pieceClass) )
                return true;
        }
        return false;
    }

    /**
     * Replaces a piece with a new one in the piece lists only (for pawn transformation purposes).
     *
     * @param piece the piece to be replaced
     * @param replacement the replacement piece
     */
    public static void replacePiece( Piece piece, Piece replacement )
    {
        List<Piece> pieces = piece.isColor() ? BLACK_PIECES : WHITE_PIECES;
        pieces.remove(piece);
        pieces.add(replacement);
    }

    /**
     * Keeps the current board intact if loading a replacement game fails.
     */
    static Runnable preservePosition() {
        Square[][] saved = new Square[SQUARES.length][];
        for (int file = 0; file < SQUARES.length; file++) {
            saved[file] = SQUARES[file].clone();
        }
        List<Piece> white = new ArrayList<>(WHITE_PIECES);
        List<Piece> black = new ArrayList<>(BLACK_PIECES);
        List<Piece> captured = new ArrayList<>(BEATEN_PIECES);
        Square enPassant = enPassanteSquare;
        Square whiteKingSquare = WHITE_KING.getSquare();
        Square blackKingSquare = BLACK_KING.getSquare();
        boolean whiteKingMoved = WHITE_KING.hasMoved();
        boolean blackKingMoved = BLACK_KING.hasMoved();
        return () -> {
            for (int file = 0; file < SQUARES.length; file++) {
                System.arraycopy(saved[file], 0, SQUARES[file], 0, saved[file].length);
            }
            WHITE_PIECES.clear();
            WHITE_PIECES.addAll(white);
            BLACK_PIECES.clear();
            BLACK_PIECES.addAll(black);
            BEATEN_PIECES.clear();
            BEATEN_PIECES.addAll(captured);
            enPassanteSquare = enPassant;
            WHITE_KING.setSquare(whiteKingSquare);
            BLACK_KING.setSquare(blackKingSquare);
            WHITE_KING.setMoved(whiteKingMoved);
            BLACK_KING.setMoved(blackKingMoved);
        };
    }

    public static void reset()
    {
        createSquares();
        WHITE_PIECES.clear();
        BLACK_PIECES.clear();
        BEATEN_PIECES.clear();
        enPassanteSquare = null;
        WHITE_KING.setSquare(Board.SQUARES[4][0]);
        WHITE_KING.setMoved( false );
        BLACK_KING.setSquare(Board.SQUARES[4][7]);
        BLACK_KING.setMoved( false );
    }

    /**
     * Getter method for the squaresCopy field.
     *
     * @return squaresCopy array
     */
    public Square[][] getSquaresCopy()
    {
        return squaresCopy;
    }
}
