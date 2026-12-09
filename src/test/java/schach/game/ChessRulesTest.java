package schach.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import schach.Util;
import schach.pieces.Knight;
import schach.pieces.Pawn;
import schach.pieces.Piece;
import schach.pieces.Queen;
import schach.pieces.Rook;

public class ChessRulesTest {
    @TempDir
    public Path temp;

    @AfterEach
    public void reset() {
        Game.reset();
    }

    private Match start() {
        Match result = new Match(new Player(false, true), new Player(true, true));
        Game.currentMatch = result;
        return result;
    }

    private Move play(Match game, String notation) {
        Move move = Util.stringToMove(notation, Board.SQUARES, game.getTurn().isColor());
        assertTrue(game.moveHandler(move, false), notation);
        game.swapTurn();
        return move;
    }

    private boolean legal(Match game, String notation) {
        return Util.stringToMove(notation, Board.SQUARES, game.getTurn().isColor())
                .isAllowed(Board.SQUARES, true);
    }

    @Test
    public void enPassantExpiresAndUndoRestoresExactlyOnePawn() {
        Match game = start();
        for (String m : new String[] {"e2-e4", "a7-a6", "e4-e5", "d7-d5"}) play(game, m);
        assertTrue(legal(game, "e5-d6"));
        Move capture = play(game, "e5-d6");
        assertTrue(Board.SQUARES[3][4].isEmpty());
        assertEquals(15, Board.BLACK_PIECES.size());
        capture.undo(Board.SQUARES);
        game.swapTurn();
        assertTrue(Board.SQUARES[3][5].isEmpty());
        assertTrue(Board.SQUARES[3][4].getPiece() instanceof Pawn);
        assertEquals(16, Board.BLACK_PIECES.size());
        assertTrue(legal(game, "e5-d6"));
        play(game, "a2-a3");
        play(game, "a6-a5");
        assertFalse(legal(game, "e5-d6"));
    }

    @Test
    public void enPassantCannotExposeTheKingToARook() {
        Match game = start();
        for (String m : new String[] {"e2-e4", "a7-a6", "e4-e5", "d7-d5"}) play(game, m);
        relocate(Board.BLACK_KING, Board.SQUARES[0][7]);
        for (int rank = 5; rank < 7; rank++) Board.SQUARES[4][rank].removePiece();
        Square e8 = Board.SQUARES[4][7];
        e8.setPiece(new Rook(e8, true));
        assertFalse(legal(game, "e5-d6"));
        assertTrue(Board.SQUARES[3][4].getPiece() instanceof Pawn);
    }

    @Test
    public void castlingRequiresTheRookAClearPathAndSafeKingSquares() {
        Match game = start();
        Board.SQUARES[3][0].removePiece();
        Board.SQUARES[2][0].removePiece();
        assertFalse(legal(game, "e1-c1")); // Knight still on b1
        Board.SQUARES[1][0].removePiece();
        assertTrue(legal(game, "e1-c1"));
        Piece rook = Board.SQUARES[0][0].getPiece();
        Board.SQUARES[0][0].removePiece();
        assertFalse(legal(game, "e1-c1"));
        Board.SQUARES[0][0].setPiece(rook);
        for (int file = 2; file <= 4; file++) {
            Square attackFrom = Board.SQUARES[file][1];
            Piece saved = attackFrom.getPiece();
            attackFrom.setPiece(new Rook(attackFrom, true));
            assertFalse(legal(game, "e1-c1"));
            attackFrom.setPiece(saved);
        }
        Move castle = play(game, "e1-c1");
        assertSame(rook, Board.SQUARES[3][0].getPiece());
        castle.undo(Board.SQUARES);
        assertSame(rook, Board.SQUARES[0][0].getPiece());
        assertFalse(rook.hasMoved());
    }

    private void relocate(Piece piece, Square to) {
        piece.getSquare().removePiece();
        piece.setSquare(to);
        to.setPiece(piece);
    }

    @Test
    public void detectsMateAndStalemateSeparately() {
        Match game = start();
        for (String m : new String[] {"f2-f3", "e7-e5", "g2-g4"}) play(game, m);
        assertTrue(game.moveHandler(Util.stringToMove("d8-h4", Board.SQUARES, true), false));
        game.determineGameStatus();
        assertEquals(2, game.getStatus());

        game = start();
        for (Square[] file : Board.SQUARES) for (Square square : file) square.removePiece();
        Board.BLACK_PIECES.clear();
        Board.WHITE_PIECES.clear();
        relocate(Board.BLACK_KING, Board.SQUARES[0][7]);
        relocate(Board.WHITE_KING, Board.SQUARES[2][5]);
        Square b6 = Board.SQUARES[1][5];
        b6.setPiece(new Queen(b6, false));
        Board.addPieces(Board.SQUARES, Board.WHITE_PIECES, false);
        Board.addPieces(Board.SQUARES, Board.BLACK_PIECES, true);
        game.determineGameStatus();
        assertFalse(game.isCheck());
        assertEquals(3, game.getStatus());
    }

    @Test
    public void saveAndLoadReplayUnderpromotionAndRejectBrokenHistoryWithoutChangingTheGame() throws IOException {
        Match game = start();
        for (String m : new String[] {"a2-a4", "h7-h5", "a4-a5", "h5-h4", "a5-a6", "h4-h3", "a6-b7", "h3-g2", "b7-a8K"})
            play(game, m);
        Path path = temp.resolve("custom/position.savegame");
        SaveGame.save(game, path);
        assertTrue(Files.readString(path).contains("b7-a8K"));
        SaveGame.load(path);
        assertTrue(Board.SQUARES[0][7].getPiece() instanceof Knight);
        assertEquals(9, Game.currentMatch.getHistory().size());
        Match loaded = Game.currentMatch;
        assertTrue(loaded.getTurn().isColor());
        Piece promoted = Board.SQUARES[0][7].getPiece();
        Files.writeString(path, Files.readString(path) + "a1-a7\n");
        assertThrows(IOException.class, () -> SaveGame.load(path));
        assertSame(loaded, Game.currentMatch);
        assertSame(promoted, Board.SQUARES[0][7].getPiece());
        assertEquals(9, loaded.getHistory().size());
    }

    @Test
    public void undoAndRedoMateRestorePlayabilityAndPersistIt() throws IOException {
        Match game = start();
        for (String m : new String[] {"f2-f3", "e7-e5", "g2-g4", "d8-h4"}) play(game, m);
        game.updateStatusForTurn();
        assertFalse(game.isActive());
        game.undoLastMove();
        assertTrue(game.isActive());
        assertEquals(0, game.getStatus());
        Path resumed = temp.resolve("resumed.savegame");
        SaveGame.save(game, resumed);
        game.redoLastMove();
        assertFalse(game.isActive());
        assertEquals(2, game.getStatus());
        SaveGame.load(resumed);
        assertTrue(Game.currentMatch.isActive());
        assertTrue(legal(Game.currentMatch, "d8-h4"));
    }

    @Test
    public void checkNamesTheThreatenedSideAndMateNamesTheWinner() {
        assertEquals("Player White is in check!", Util.statusMessage(1, false));
        assertEquals("Player Black wins the game!", Util.statusMessage(2, false));
    }

    @Test
    public void selectedSquareFromAPreviousGameCannotMoveAPieceInTheNewGame() {
        start();
        Square previous = Board.SQUARES[4][1];
        Match next = start();
        assertFalse(next.moveHandler(new Move(false, previous, Board.SQUARES[4][3]), false));
        assertTrue(Board.SQUARES[4][3].isEmpty());
        assertTrue(Board.SQUARES[4][1].getPiece() instanceof Pawn);
    }

    @Test
    public void consoleUndoHandsTheComputerItsOwnTurnBack() {
        Game.useGUI = false;
        Match match = new Match(new Player(false, true), new Player(true, false));
        Game.currentMatch = match;
        match.getInput().setScanner(new java.util.Scanner("e2-e4\nundo 1\na2-a3"));
        match.run();
        assertEquals(4, match.getHistory().size());
        assertEquals("a2-a3", Util.moveToInput(match.getHistory().get(2)));
        for (int i = 0; i < 4; i++) {
            assertEquals(i % 2 == 1, match.getHistory().get(i).isPlayerColor());
        }
    }

    @Test
    public void expiredConsoleSaveDoesNotStartATimerOrAcceptInput() throws IOException {
        Game.useGUI = false;
        Path path = temp.resolve("flagged.savegame");
        Files.writeString(
                path,
                "date: 2020-07-06\nplayers: playerOne[true,true];playerTwo[false,true]\n"
                        + "match: turn[2];status[0];clocks[1]\nclocks: [00:30];[00:00]\n---\n");
        SaveGame.load(path);
        Match loaded = Game.currentMatch;
        assertSame(loaded.getPlayerTwo(), loaded.getTimedOutPlayer());
        assertTrue(loaded.timeoutMessage().contains("Black wins"));
        loaded.getInput().setScanner(new java.util.Scanner("e2-e4"));
        loaded.run();
        assertTrue(loaded.getHistory().isEmpty());
        assertFalse(loaded.getTurn().getChessClock().isActive());
    }

    @Test
    public void acceptedMoveStopsTheMoversClockBeforeRendering() {
        Match match = start();
        match.getPlayerOne().setChessClock(new ChessClock(0, 1));
        match.getPlayerTwo().setChessClock(new ChessClock(0, 2));
        match.getPlayerOne().getChessClock().run();
        assertTrue(match.moveHandler(Util.stringToMove("a2-a3", Board.SQUARES, false), false));
        assertFalse(match.getPlayerOne().getChessClock().isActive());
        assertFalse(match.getPlayerTwo().getChessClock().isActive());
        assertNull(match.getTimedOutPlayer());
    }

    @Test
    public void timedConsoleSaveLoadsAndRunsWithoutAToolkit() throws IOException {
        Game.useGUI = false;
        Path path = temp.resolve("timed.savegame");
        Files.writeString(
                path,
                "date: 2020-07-06\nplayers: playerOne[false,true];playerTwo[true,true]\n"
                        + "match: turn[1];status[0];clocks[1]\nclocks: [04:21];[00:30]\n---\n");
        SaveGame.load(path);
        assertEquals("04:21", Game.currentMatch.getPlayerOne().getChessClock().getTimeString());
        assertEquals("00:30", Game.currentMatch.getPlayerTwo().getChessClock().getTimeString());
        Game.currentMatch.getInput().setScanner(new java.util.Scanner("e2-e4"));
        Game.currentMatch.run();
        assertEquals(1, Game.currentMatch.getHistory().size());
    }

    @Test
    public void legacyMoveFormatRestoresTheEnPassantWindow() throws IOException {
        Path path = temp.resolve("legacy.savegame");
        Files.writeString(
                path,
                "date: 2020-07-06\nplayers: playerOne[false,true];playerTwo[true,true]\n"
                        + "match: turn[1];status[0];clocks[0]\n---\ne2-e4\na7-a6\ne4-e5\nd7-d5\n");
        SaveGame.load(path);
        assertTrue(legal(Game.currentMatch, "e5-d6"));
    }
}
