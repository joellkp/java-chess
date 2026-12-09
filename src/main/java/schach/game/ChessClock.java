package schach.game;

import java.time.Duration;
import java.util.Timer;
import java.util.TimerTask;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Label;
import javafx.scene.input.ScrollEvent;
import schach.view.ConsoleDisplay;

/**
 * A Chessclock class which is usable in the GUI and console. This clock uses a task which runs each second to
 * decrease the duration by a second. It has two properties which can be used for custom listeners and event handler.
 * The graphical client binds a label lazily; console games use the clock without a JavaFX toolkit.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class ChessClock {
    private volatile boolean active;
    private final BooleanProperty ended = new SimpleBooleanProperty(false);
    private final StringProperty timeString = new SimpleStringProperty();
    private volatile Duration duration;
    private Timer timer;
    private Label label;

    public ChessClock() {
        this(0, 30);
    }

    public ChessClock(int minutes, int seconds) {
        duration = Duration.ofMinutes(minutes).plusSeconds(seconds);
        timeString.setValue(durationToStringFormat(duration));
    }

    public Label getLabel() {
        if (label == null) {
            label = new Label();
            label.textProperty().bind(timeString);
        }
        return label;
    }

    public void start() {
        if (timer != null) return;
        timer = new Timer("Chess clock", true);
        boolean graphical = label != null;
        timer.scheduleAtFixedRate(
                new TimerTask() {
                    @Override
                    public void run() {
                        if (graphical) Platform.runLater(ChessClock.this::tick);
                        else tick();
                    }
                },
                1000,
                1000);
    }

    private void tick() {
        Match match = Game.currentMatch;
        if (match == null) return;
        synchronized (match) {
            if (!active || !match.isActive() || match.getTurn().getChessClock() != this) return;
            if (!duration.isZero()) duration = duration.minusSeconds(1);
            timeString.setValue(durationToStringFormat(duration));
            if (duration.isZero()) {
                match.restoreClockResult();
                ended.setValue(true);
                if (!Game.useGUI) ConsoleDisplay.displayTimerEnd();
            }
        }
    }

    /**
     * Runs the clock and decreases the duration each second if task started.
     */
    public void run() {
        this.active = true;
    }

    /**
     * Pauses the clock but keeps the task running.
     */
    public void pause() {
        this.active = false;
    }

    /**
     * Ends the clock and task so it can't be used again. (Used for reset)
     */
    public void stop() {
        this.active = false;
        if (timer != null) timer.cancel();
    }

    /**
     * Scrollevent Handler to increase and decrease a clock's timer.
     *
     * @param event the scroll event
     */
    public void adjustStartingTime(ScrollEvent event) {
        ChessClock clock = this;
        if (event.getDeltaY() > 0) {
            if (clock.getDuration().toSecondsPart() >= 30 && clock.getDuration().toMinutesPart() < 60) {
                clock.setDuration(clock.getDuration().plusMinutes(1));
                clock.setSeconds(0);
            } else {
                clock.setSeconds(30);
            }
        } else {
            if (clock.getDuration().toSecondsPart() > 30) {
                clock.setSeconds(30);
            } else if (clock.getDuration().toSecondsPart() > 0
                    && clock.getDuration().toMinutesPart() > 0) {
                if (clock.getDuration().toMinutesPart() == 0) {
                    clock.setSeconds(1);
                } else {
                    clock.setSeconds(0);
                }
            } else if (clock.getDuration().toMinutesPart() > 0) {
                clock.setDuration(clock.getDuration().minusMinutes(1));
                clock.setSeconds(30);
            }
        }
        timeString.setValue(durationToStringFormat(duration));
    }

    /**
     * Transforms a given duration to the correct string format.
     *
     * @param duration the duration to be transformed
     * @return the duration in string format (digital clock format)
     */
    public static String durationToStringFormat(Duration duration) {
        return String.format("%02d:%02d", duration.toMinutes(), duration.toSecondsPart());
    }

    /**
     * Sets the duration's minute amount to a certain value.
     *
     * @param minutes the minute amount
     */
    public void setMinutes(int minutes) {
        duration = duration.minusMinutes(duration.toMinutesPart());
        duration = duration.plusMinutes(minutes);
    }

    /**
     * Sets the duration's second amount to a certain value.
     *
     * @param seconds the second amount
     */
    public void setSeconds(int seconds) {
        duration = duration.minusSeconds(duration.toSecondsPart());
        duration = duration.plusSeconds(seconds);
    }

    /**
     * Getter for the active status of the clock.
     *
     * @return the active status
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Setter for the active status of the clock.
     *
     * @param active the active status to be set
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Getter for the time string which contains the duration in digital clock text format.
     *
     * @return the time string
     */
    public String getTimeString() {
        return durationToStringFormat(duration);
    }

    /**
     * Getter for the time string property which can be used for GUI bindings etc.
     *
     * @return the time string property
     */
    public StringProperty timeStringProperty() {
        return timeString;
    }

    /**
     * Getter for the clock's duration.
     *
     * @return the current duration of the clock
     */
    public Duration getDuration() {
        return duration;
    }

    /**
     * Setter for the clock's duration.
     *
     * @param duration the clock's duration to be set
     */
    public void setDuration(Duration duration) {
        this.duration = duration;
    }

    /**
     * Getter for the ended property. When a clock has reached 0, it will change it's value.
     *
     * @return the ended property of the clock
     */
    public BooleanProperty endedProperty() {
        return ended;
    }
}
