package schach.game;

import schach.Util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads and writes move histories in the text savegame format. Original authors: Gruppe 18, joell. */
public class SaveGame {
    public static final Path DIRECTORY = Path.of("savegame");
    private static final Pattern PLAYERS = Pattern.compile(
            "players: playerOne\\[(true|false),(true|false)\\];playerTwo\\[(true|false),(true|false)\\]");
    private static final Pattern MATCH = Pattern.compile("match: turn\\[([12])\\];status\\[([0-3])\\];clocks\\[([01])\\]");
    private static final Pattern CLOCKS = Pattern.compile("clocks: \\[(\\d{2,3}):([0-5]\\d)\\];\\[(\\d{2,3}):([0-5]\\d)\\]");
    private static final Pattern MOVE = Pattern.compile("[a-h][1-8]-[a-h][1-8][QRBK]?");
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    public static Path save(Match match) throws IOException {
        String timestamp = LocalDateTime.now().format(FILE_TIME);
        Path path = DIRECTORY.resolve("savegame_" + timestamp + "_" + UUID.randomUUID() + ".savegame");
        save(match, path);
        return path;
    }

    static void save(Match match, Path path) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("date: " + LocalDate.now());
        Player one = match.getPlayerOne();
        Player two = match.getPlayerTwo();
        lines.add("players: playerOne[" + one.isColor() + "," + one.isHuman() + "];playerTwo["
                + two.isColor() + "," + two.isHuman() + "]");
        lines.add("match: turn[" + (match.getTurn() == one ? 1 : 2) + "];status[" + match.getStatus()
                + "];clocks[" + (Game.useClocks ? 1 : 0) + "]");
        if (Game.useClocks) {
            lines.add("clocks: [" + one.getChessClock().getTimeString() + "];[" + two.getChessClock().getTimeString() + "]");
        }
        lines.add("---");
        for (Move move : match.getHistory()) {
            lines.add(Util.moveToInput(move));
        }
        Path parent = path.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, ".chess-", ".tmp");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public static void load(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.size() < 4 || !lines.get(0).matches("date: [0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            throw new IOException("Invalid savegame header");
        }
        Matcher players = expect(PLAYERS, lines.get(1));
        Player one = new Player(Boolean.parseBoolean(players.group(1)), Boolean.parseBoolean(players.group(2)));
        Player two = new Player(Boolean.parseBoolean(players.group(3)), Boolean.parseBoolean(players.group(4)));
        if (one.isColor() == two.isColor()) {
            throw new IOException("The players must have different colors");
        }
        Matcher match = expect(MATCH, lines.get(2));
        boolean withClocks = match.group(3).equals("1");
        int separator = withClocks ? 4 : 3;
        if (lines.size() <= separator || !"---".equals(lines.get(separator))) {
            throw new IOException("Missing move history");
        }
        Matcher clocks = withClocks ? expect(CLOCKS, lines.get(3)) : null;
        Runnable restore = Board.preservePosition();
        boolean loaded = false;
        try {
            Match candidate = new Match(one, two);
            for (int i = separator + 1; i < lines.size(); i++) {
                String notation = lines.get(i);
                expect(MOVE, notation);
                Move move = Util.stringToMove(notation, Board.SQUARES, candidate.getTurn().isColor());
                if (!candidate.moveHandler(move, false) || (notation.length() == 6 && move.getType() != 2)) {
                    throw new IOException("Illegal move on line " + (i + 1));
                }
                candidate.swapTurn();
            }
            if (candidate.getTurn() != ("1".equals(match.group(1)) ? one : two)) {
                throw new IOException("Turn disagrees with the move history");
            }
            candidate.updateStatusForTurn();
            if (withClocks) {
                one.setChessClock(new ChessClock(Integer.parseInt(clocks.group(1)), Integer.parseInt(clocks.group(2))));
                two.setChessClock(new ChessClock(Integer.parseInt(clocks.group(3)), Integer.parseInt(clocks.group(4))));
            }
            if (withClocks) {
                if (one.getChessClock().getDuration().isZero() && two.getChessClock().getDuration().isZero()) {
                    throw new IOException("Both clocks are expired");
                }
                candidate.restoreClockResult();
            }
            Match previous = Game.currentMatch;
            if (previous != null) {
                if (previous.getPlayerOne().getChessClock() != null) previous.getPlayerOne().getChessClock().stop();
                if (previous.getPlayerTwo().getChessClock() != null) previous.getPlayerTwo().getChessClock().stop();
            }
            Game.useClocks = withClocks;
            Game.currentMatch = candidate;
            loaded = true;
        } finally {
            if (!loaded) restore.run();
        }
    }

    private static Matcher expect(Pattern pattern, String line) throws IOException {
        Matcher match = pattern.matcher(line);
        if (!match.matches()) throw new IOException("Invalid savegame data");
        return match;
    }
}
