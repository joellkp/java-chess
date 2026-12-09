package schach.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import schach.Util;
import schach.controller.BoardController;
import schach.controller.NewGameController;
import schach.view.BoardView;
import schach.view.MainMenuView;
import schach.view.NewGameView;
import schach.view.SettingsView;

public class ChessGuiTest {
    @TempDir
    public Path temp;

    @BeforeAll
    public static void startJavaFx() {
        Platform.startup(() -> Platform.setImplicitExit(false));
    }

    private static <T> T onFx(Callable<T> code) throws Exception {
        FutureTask<T> call = new FutureTask<>(code);
        Platform.runLater(call);
        return call.get(10, TimeUnit.SECONDS);
    }

    @AfterEach
    public void stopClocks() throws Exception {
        onFx(() -> {
            Game.reset();
            Game.useGUI = true;
            Game.settingRotateBoard = true;
            return null;
        });
    }

    private static BoardView showBoard() {
        MainMenuView menu = new MainMenuView();
        Scene scene = new Scene(menu, 1600, 900);
        BoardView board = new BoardView();
        new BoardController(menu, new SettingsView(), board, scene);
        new GUIMatchModel().runWithGUI(scene, board);
        return board;
    }

    private static Match game(boolean computer, int seconds) {
        Game.useGUI = true;
        Game.useClocks = seconds > 0;
        Match match = new Match(new Player(false, true), new Player(true, !computer));
        Game.currentMatch = match;
        if (Game.useClocks) {
            match.getPlayerOne().setChessClock(new ChessClock(0, seconds));
            match.getPlayerTwo().setChessClock(new ChessClock(0, 30));
        }
        return match;
    }

    private static Button at(BoardView board, int file, int rank) {
        return board.getSquaresPane().getChildren().stream()
                .map(Button.class::cast)
                .filter(b -> (file + " " + rank).equals(b.getId()))
                .findFirst()
                .orElseThrow();
    }

    private static void clickMove(BoardView board, String from, String to) {
        at(board, from.charAt(0) - 'a', from.charAt(1) - '1').fire();
        at(board, to.charAt(0) - 'a', to.charAt(1) - '1').fire();
    }

    private static void checkLabels(BoardView board, boolean black) {
        for (int i = 0; i < 8; i++) {
            final int index = i;
            String file = String.valueOf((char) ((black ? 'h' : 'a') + (black ? -i : i)));
            String rank = String.valueOf(black ? i + 1 : 8 - i);
            assertTrue(board.getChildren().stream()
                    .anyMatch(n -> n instanceof Label
                            && n.getLayoutX() == 340 + 80 * index
                            && ((Label) n).getText().equals(file)));
            assertTrue(board.getChildren().stream()
                    .anyMatch(n -> n instanceof Label
                            && n.getLayoutY() == 140 + 80 * index
                            && ((Label) n).getText().equals(rank)));
        }
    }

    private static void assertCell(BoardView board, int file, int rank, int column, int row, boolean dark) {
        Button cell = at(board, file, rank);
        assertEquals(column, GridPane.getColumnIndex(cell).intValue());
        assertEquals(row, GridPane.getRowIndex(cell).intValue());
        assertTrue(cell.getStyle().contains(dark ? "#484848" : "white"));
    }

    @Test
    public void boardRotatesPiecesAndCoordinatesTogether() throws Exception {
        onFx(() -> {
            Match match = game(false, 0);
            Game.settingRotateBoard = true;
            BoardView board = showBoard();
            checkLabels(board, false);
            assertCell(board, 0, 0, 0, 7, true);
            assertCell(board, 7, 0, 7, 7, false);
            clickMove(board, "c2", "c4");
            assertEquals(1, match.getHistory().size());
            checkLabels(board, true);
            assertCell(board, 0, 0, 7, 0, true);
            assertCell(board, 7, 7, 0, 7, true);
            assertCell(board, 2, 3, 5, 3, false);
            assertNotNull(at(board, 2, 3).getGraphic());
            assertNull(at(board, 2, 1).getGraphic());
            clickMove(board, "g8", "f6");
            checkLabels(board, false);
            assertNotNull(at(board, 5, 5).getGraphic());
            return null;
        });
    }

    @Test
    public void pauseCanResumePlayButCannotResumeCheckmateOrRedoMate() throws Exception {
        onFx(() -> {
            Match match = game(false, 30);
            BoardView board = showBoard();
            board.getPauseClock().fire();
            assertTrue(match.isPaused());
            clickMove(board, "f2", "f3");
            assertTrue(match.getHistory().isEmpty());
            board.getPauseClock().fire();
            assertTrue(match.isActive());
            clickMove(board, "f2", "f3");
            clickMove(board, "e7", "e5");
            clickMove(board, "g2", "g4");
            clickMove(board, "d8", "h4");
            assertEquals(2, match.getStatus());
            assertTrue(board.getPauseClock().isDisabled());
            board.getPauseClock().fire();
            assertFalse(match.isActive());
            board.getUndo().fire();
            assertTrue(match.isActive());
            board.getRedo().fire();
            board.getPauseClock().fire();
            assertFalse(match.isActive());
            assertFalse(match.getTurn().getChessClock().isActive());
            return null;
        });
    }

    @Test
    public void expirationSurvivesGuiSaveReloadAndRejectsMoves() throws Exception {
        CountDownLatch ended = new CountDownLatch(1);
        BoardView live = onFx(() -> {
            Match match = game(false, 1);
            BoardView board = showBoard();
            match.getPlayerOne().getChessClock().endedProperty().addListener((o, prev, now) -> ended.countDown());
            return board;
        });
        assertTrue(ended.await(6, TimeUnit.SECONDS));
        onFx(() -> {
            assertTrue(live.getStatusLabel().getText().contains("Black wins"));
            Path save = temp.resolve("expired.savegame");
            SaveGame.save(Game.currentMatch, save);
            SaveGame.load(save);
            Match loaded = Game.currentMatch;
            BoardView board = showBoard();
            assertSame(loaded.getPlayerOne(), loaded.getTimedOutPlayer());
            assertTrue(board.getStatusLabel().getText().contains("Black wins"));
            board.getPauseClock().fire();
            clickMove(board, "e2", "e4");
            assertTrue(board.getPauseClock().isDisabled());
            assertFalse(loaded.isActive());
            assertFalse(loaded.moveHandler(Util.stringToMove("e2-e4", Board.SQUARES, false), false));
            assertTrue(loaded.getHistory().isEmpty());
            return null;
        });
    }

    @Test
    public void returningFromSettingsReflectsClockExpiryAndOrientationChange() throws Exception {
        CountDownLatch ended = new CountDownLatch(1);
        Scene scene = onFx(() -> {
            Match match = game(false, 30);
            match.getPlayerTwo().setChessClock(new ChessClock(0, 1));
            MainMenuView menu = new MainMenuView();
            SettingsView settings = new SettingsView();
            BoardView board = new BoardView();
            Scene window = new Scene(menu, 1600, 900);
            new schach.controller.SettingsController(menu, settings, board, window);
            new BoardController(menu, settings, board, window);
            new GUIMatchModel().runWithGUI(window, board);
            match.getPlayerTwo().getChessClock().endedProperty().addListener((o, prev, now) -> ended.countDown());
            clickMove(board, "c2", "c4");
            checkLabels(board, true);
            board.getBtnSettings().fire();
            assertSame(settings, window.getRoot());
            settings.getChooseIfFlip().fire();
            assertFalse(Game.settingRotateBoard);
            return window;
        });
        assertTrue(ended.await(6, TimeUnit.SECONDS));
        onFx(() -> {
            ((SettingsView) scene.getRoot()).getBtnGame().fire();
            BoardView board = (BoardView) scene.getRoot();
            assertTrue(board.getStatusLabel().isVisible());
            assertTrue(board.getStatusLabel().getText().contains("White wins"));
            assertTrue(board.getPauseClock().isDisabled());
            assertTrue(at(board, 4, 6).isDisabled());
            checkLabels(board, false);
            return null;
        });
    }

    @Test
    public void resumeCannotReactivateStalemate() throws Exception {
        onFx(() -> {
            Match match = game(false, 30);
            for (Square[] file : Board.SQUARES) for (Square square : file) square.removePiece();
            Board.BLACK_PIECES.clear();
            Board.WHITE_PIECES.clear();
            Square a8 = Board.SQUARES[0][7];
            a8.setPiece(Board.BLACK_KING);
            Board.BLACK_KING.setSquare(a8);
            Square c6 = Board.SQUARES[2][5];
            c6.setPiece(Board.WHITE_KING);
            Board.WHITE_KING.setSquare(c6);
            Square b6 = Board.SQUARES[1][5];
            b6.setPiece(new schach.pieces.Queen(b6, false));
            Board.addPieces(Board.SQUARES, Board.WHITE_PIECES, false);
            Board.addPieces(Board.SQUARES, Board.BLACK_PIECES, true);
            match.swapTurn();
            match.updateStatusForTurn();
            assertEquals(3, match.getStatus());
            BoardView board = showBoard();
            board.getPauseClock().fire();
            assertFalse(match.isActive());
            assertFalse(match.getTurn().getChessClock().isActive());
            return null;
        });
    }

    @Test
    public void secondGameUsesTheStillCheckedClockControl() throws Exception {
        onFx(() -> {
            MainMenuView menu = new MainMenuView();
            NewGameView form = new NewGameView();
            Scene scene = new Scene(form, 1600, 900);
            new NewGameController(menu, form, new SettingsView(), scene);
            form.getChooseOpponent().setValue(Game.languagePack.getString("human"));
            form.getUseClocks().fire();
            for (int i = 0; i < 2; i++) {
                scene.setRoot(form);
                assertTrue(form.getUseClocks().isSelected());
                form.getBtnStart().fire();
                BoardView board = (BoardView) scene.getRoot();
                assertTrue(Game.useClocks);
                assertTrue(board.getChildren()
                        .contains(Game.currentMatch.getTurn().getChessClock().getLabel()));
                assertTrue(Game.currentMatch.getTurn().getChessClock().isActive());
                board.getBtnExitGame().fire();
            }
            return null;
        });
    }

    @Test
    public void undoAgainstTheComputerRestoresAHumanDecision() throws Exception {
        onFx(() -> {
            Match match = game(true, 0);
            BoardView board = showBoard();
            clickMove(board, "e2", "e4");
            assertEquals(2, match.getHistory().size());
            board.getUndo().fire();
            assertTrue(match.getHistory().isEmpty());
            assertTrue(match.getTurn().isHuman());
            board.getRedo().fire();
            assertEquals(2, match.getHistory().size());
            assertTrue(match.getTurn().isHuman());
            return null;
        });
    }
}
