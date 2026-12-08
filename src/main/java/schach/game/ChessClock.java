package schach.game;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Label;
import javafx.scene.input.ScrollEvent;
import schach.view.ConsoleDisplay;

import java.time.Duration;
import java.util.Timer;
import java.util.TimerTask;

/**
 * A Chessclock class which is usable in the GUI and console. This clock uses a task which runs each second to
 * decrease the duration by a second. It has two properties which can be used for custom listeners and event handler.
 * This class extends the Label class so in order to display the duration it requires to use the setText method to update
 * the node element.
 *
 *
 * @author Gruppe 18
 * @author joell
 *
 */
public class ChessClock extends Label
{

    private boolean active = false; // if true and task is currently running it will decrease the duration each second
    private final BooleanProperty ended = new SimpleBooleanProperty( false ); // is true if duration reached 0
    private final StringProperty timeString = new SimpleStringProperty( "00:00" ); // use durationToStringFormat to make the duration to the correct format
    private Duration duration = Duration.ofSeconds( 30 );
    private final Timer secondTimer = new Timer();
    // Task which decreases the clock's duration by one second each second and stops the running match once a timer hits 0.
    private final TimerTask secondTimerTask = new TimerTask()
    {
        @Override
        public void run()
        {
            Platform.runLater(() ->
            {
                if ( active && duration.toSeconds() > 0 )
                {
                    ended.setValue( false );
                    duration = duration.minusSeconds(1);
                    if ( duration.toSeconds() == 0) { clockHitZero(); }
                }
                timeString.setValue( durationToStringFormat( duration ) );
                setLabelText( timeString.getValue() );
            } );
        }
    };

    /**
     * Simple constructor for a chessclock.
     */
    public ChessClock() {
        this.timeString.setValue( durationToStringFormat( this.duration ) );
        this.setText( this.timeString.getValue() );
        if ( Game.useGUI ) { this.addEventHandler( ScrollEvent.SCROLL, ChessClock::scrollClock ); }
    }

    /**
     * Constructor for a chessclock with a selected starttime.
     *
     * @param minutes the minutes amount of the duration
     * @param seconds the seconds amount of the duration
     */
    public ChessClock( int minutes, int seconds )
    {
        duration = Duration.ofSeconds( 0 );
        this.duration = this.duration.plusMinutes( minutes );
        this.duration = this.duration.plusSeconds( seconds );
        this.timeString.setValue( durationToStringFormat( this.duration ) );
        this.setText( this.timeString.getValue() );
        if ( Game.useGUI ) { this.addEventHandler( ScrollEvent.SCROLL, ChessClock::scrollClock ); }
    }

    /**
     * Starts the task. Needs to run() in order to decrease timer.
     */
    public void start()
    {
        this.secondTimer.scheduleAtFixedRate( this.secondTimerTask, 1000, 1000);
    }

    /**
     * Runs the clock and decreases the duration each second if task started.
     */
    public void run()
    {
        this.active = true;
    }

    /**
     * Pauses the clock but keeps the task running.
     */
    public void pause()
    {
        this.active = false;
    }

    /**
     * Ends the clock and task so it can't be used again. (Used for reset)
     */
    public void stop()
    {
        this.active = false;
        this.secondTimer.cancel();
    }

    /**
     * Execute code when a clock reaches zero.
     */
    public void clockHitZero()
    {
        ended.setValue( true );
        if ( !Game.useGUI )
        {
            Game.currentMatch.active = false;
            ConsoleDisplay.displayTimerEnd();
        }
    }

    /**
     * Scrollevent Handler to increase and decrease a clock's timer.
     *
     * @param event the scroll event
     */
    public static void scrollClock( ScrollEvent event )
    {
        ChessClock clock = ( ChessClock ) event.getSource();
        if ( event.getDeltaY() > 0)
        {
            if ( clock.getDuration().toSecondsPart() >= 30 && clock.getDuration().toMinutesPart() < 60 )
            {
                clock.setDuration(clock.getDuration().plusMinutes(1));
                clock.setSeconds(0);
            }
            else { clock.setSeconds(30); }
        }
        else
        {
            if ( clock.getDuration().toSecondsPart() > 30 ) { clock.setSeconds(30); }
            else if ( clock.getDuration().toSecondsPart() > 0 && clock.getDuration().toMinutesPart() > 0 )
            {
                if ( clock.getDuration().toMinutesPart() == 0 ) { clock.setSeconds(1); }
                else { clock.setSeconds(0); }
            }
            else if ( clock.getDuration().toMinutesPart() > 0 )
            {
                clock.setDuration(clock.getDuration().minusMinutes(1));
                clock.setSeconds(30);
            }
        }
        clock.setText( durationToStringFormat( clock.getDuration() ) );
    }

    /**
     * Method to set the label text for the GUI.
     *
     * @param string the label text
     */
    public void setLabelText( String string )
    {
        this.setText( string );
    }

    /**
     * Transforms a given duration to the correct string format.
     *
     * @param duration the duration to be transformed
     * @return the duration in string format (digital clock format)
     */
    public static String durationToStringFormat( Duration duration )
    {
        return String.format("%02d:%02d", duration.toMinutes(), duration.toSecondsPart());
    }

    /**
     * Sets the duration's minute amount to a certain value.
     *
     * @param minutes the minute amount
     */
    public void setMinutes( int minutes )
    {
        duration = duration.minusMinutes( duration.toMinutesPart() );
        duration = duration.plusMinutes( minutes );
    }

    /**
     * Sets the duration's second amount to a certain value.
     *
     * @param seconds the second amount
     */
    public void setSeconds( int seconds )
    {
        duration = duration.minusSeconds( duration.toSecondsPart() );
        duration = duration.plusSeconds( seconds );
    }

    /**
     * Getter for the active status of the clock.
     *
     * @return the active status
     */
    public boolean isActive()
    {
        return active;
    }

    /**
     * Setter for the active status of the clock.
     *
     * @param active the active status to be set
     */
    public void setActive(boolean active)
    {
        this.active = active;
    }

    /**
     * Getter for the time string which contains the duration in digital clock text format.
     *
     * @return the time string
     */
    public String getTimeString()
    {
        return timeString.get();
    }

    /**
     * Getter for the time string property which can be used for GUI bindings etc.
     *
     * @return the time string property
     */
    public StringProperty timeStringProperty()
    {
        return timeString;
    }

    /**
     * Getter for the clock's duration.
     *
     * @return the current duration of the clock
     */
    public Duration getDuration()
    {
        return duration;
    }

    /**
     * Setter for the clock's duration.
     *
     * @param duration the clock's duration to be set
     */
    public void setDuration(Duration duration)
    {
        this.duration = duration;
    }

    /**
     * Getter for the ended property. When a clock has reached 0, it will change it's value.
     *
     * @return the ended property of the clock
     */
    public BooleanProperty endedProperty()
    {
        return ended;
    }
}
