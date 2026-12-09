package schach;

import javafx.scene.Node;
import javafx.scene.image.Image;
import schach.game.Move;
import schach.game.Square;
import schach.pieces.Piece;

/**
 * Utility class which delivers useful methods for implementation purposes.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class Util {

    // Use a boolean for the colors used in this game where false stands for white and true for black.
    public static final boolean WHITE = false;
    public static final boolean BLACK = true;

    /**
     * Changes a letter to a number.
     *
     * @param s input letter
     * @return number
     */
    public static int charToNum(char s) {
        switch (s) {
            case 'b':
                return 1;
            case 'c':
                return 2;
            case 'd':
                return 3;
            case 'e':
                return 4;
            case 'f':
                return 5;
            case 'g':
                return 6;
            case 'h':
                return 7;
            default:
                return 0;
        }
    }

    /**
     * Changes a number to a letter.
     *
     * @param s input number
     * @return letter
     */
    public static char numToChar(int s) {
        switch (s) {
            case 0:
                return 'a';
            case 1:
                return 'b';
            case 2:
                return 'c';
            case 3:
                return 'd';
            case 4:
                return 'e';
            case 5:
                return 'f';
            case 6:
                return 'g';
            case 7:
                return 'h';
            default:
                return 0;
        }
    }

    /**
     * Transforms a move to a string (console input).
     *
     * @param move the move to be transformed
     * @return String the console input
     */
    public static String moveToInput(Move move) {
        StringBuilder input = new StringBuilder("A0-B0");

        input.setCharAt(0, numToChar(move.getStartPoint().getX()));
        input.setCharAt(1, (char) (move.getStartPoint().getY() + '1'));
        input.setCharAt(3, numToChar(move.getEndPoint().getX()));
        input.setCharAt(4, (char) (move.getEndPoint().getY() + '1'));
        if (move.getType() == Move.PROMOTION && move.getPromotion() != 'Q') {
            input.append(move.getPromotion());
        }
        return input.toString();
    }

    /**
     * Transforms a string to a move.
     *
     * @param string the string format
     * @param squares the squares where the move is executed
     * @param playerColor the player color that executes the move
     * @return the transformed move
     */
    public static Move stringToMove(String string, Square[][] squares, boolean playerColor) {
        String[] inputSplitArray = string.split("-");
        int[] positions = new int[inputSplitArray.length * 2];
        int i = 0;

        for (String t : inputSplitArray) {
            positions[i] = Util.charToNum(t.charAt(0));
            positions[i + 1] = Character.getNumericValue(t.charAt(1)) - 1;
            i += 2;
        }
        Square startPoint = squares[positions[0]][positions[1]];
        Square endPoint = squares[positions[2]][positions[3]];
        Move move = new Move(playerColor, startPoint, endPoint);
        if (string.length() == 6) {
            move.setPromotion(string.charAt(5));
        }
        return move;
    }

    /**
     * Transforms a boolean into a color string
     *
     * @param bool false for white, true for black
     * @return the key string of the color
     */
    public static String booleanToColorString(boolean bool) {
        return bool ? "black" : "white";
    }

    /** Localized position result from the perspective of the player to move. */
    public static String statusMessage(int status, boolean colorToMove) {
        java.util.ResourceBundle text = schach.game.Game.languagePack;
        if (status == 3) return text.getString("draw");
        if (status != 1 && status != 2) return "";
        String color = booleanToColorString(status == 1 ? colorToMove : !colorToMove);
        return text.getString("player") + " " + text.getString(color) + " "
                + text.getString(status == 1 ? "check" : "checkmate");
    }

    /**
     * Reduce code size by setting a layout with x and y.
     *
     * @param nd the node
     * @param x the layout x size
     * @param y the layout y size
     */
    public static void setLayout(Node nd, int x, int y) {
        nd.setLayoutX(x);
        nd.setLayoutY(y);
    }

    /**
     * Reduce code size by setting translate with x and y.
     *
     * @param nd the node
     * @param x the layout x size
     * @param y the layout y size
     */
    public static void setTranslate(Node nd, int x, int y) {
        nd.setTranslateX(x);
        nd.setTranslateY(y);
    }

    /**
     * Receives the image of a piece.
     *
     * @param piece the piece
     * @return the image of the piece
     */
    public static Image getImage(Piece piece) {
        String color = piece.isColor() ? "Black" : "White";
        String className = piece.getClass().getSimpleName();

        return new Image(imageUrl(color + className + ".png"));
    }

    public static String imageUrl(String filename) {
        return Util.class.getResource("/images/" + filename).toExternalForm();
    }

    /**
     *
     * Checks if input letter is between a and h.
     *
     * @param s input letter
     * @return true if input letter is valid
     *
     */
    public static boolean isValidChar(char s) {
        return s >= 'a' && s <= 'h';
    }

    /**
     * Checks if input number is between 1 and 8.
     *
     * @param s input number
     * @return true if input number is valid
     */
    public static boolean isValidNum(char s) {
        return s >= '1' && s <= '8';
    }
}
