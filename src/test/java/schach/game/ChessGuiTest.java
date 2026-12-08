package schach.game;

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

import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class ChessGuiTest {
    @TempDir public Path temp;

    @BeforeAll public static void startJavaFx() {
        Platform.startup(() -> Platform.setImplicitExit(false));
    }

    private static <T> T onFx(Callable<T> code) throws Exception {
        FutureTask<T> call = new FutureTask<>(code);
        Platform.runLater(call);
        return call.get(10, TimeUnit.SECONDS);
    }

    @AfterEach public void stopClocks() throws Exception {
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
        return board.getSquaresPane().getChildren().stream().map(Button.class::cast)
                .filter(b -> (file + " " + rank).equals(b.getId())).findFirst().orElseThrow();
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
            assertTrue(board.getChildren().stream().anyMatch(n -> n instanceof Label
                    && n.getLayoutX() == 340 + 80 * index && ((Label)n).getText().equals(file)));
            assertTrue(board.getChildren().stream().anyMatch(n -> n instanceof Label
                    && n.getLayoutY() == 140 + 80 * index && ((Label)n).getText().equals(rank)));
        }
    }

    private static void assertCell(BoardView board, int file, int rank, int column, int row, boolean dark) {
        Button cell = at(board, file, rank);
        assertEquals(column, GridPane.getColumnIndex(cell).intValue());
        assertEquals(row, GridPane.getRowIndex(cell).intValue());
        assertTrue(cell.getStyle().contains(dark ? "#484848" : "white"));
    }

    @Test public void boardRotatesPiecesAndCoordinatesTogether() throws Exception {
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

}
