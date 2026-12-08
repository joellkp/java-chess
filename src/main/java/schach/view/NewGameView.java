package schach.view;

import schach.Util;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import schach.game.ChessClock;
import schach.game.Game;

/**
 * The new game view class which handles the view when creating a new match.
 *
 *
 * @author Gruppe 18
 *
 */
@SuppressWarnings("PMD.DataClass")
public class NewGameView extends GridPane
{

    private final Label lblColor = new Label( "" );
    private final Button btnBack = new Button( "  "+ Game.languagePack.getString( "mainMenu" ) );
    private final Button btnStart = new Button( "  "+ Game.languagePack.getString( "startGame" ) );
    private final Button settings = new Button( "  "+ Game.languagePack.getString( "settings" ) );
    private final CheckBox useClocks = new CheckBox();
    private final ChessClock chessClockOne = new ChessClock();
    private final ChessClock chessClockTwo = new ChessClock();
    private final ComboBox<String> chooseOpponent = new ComboBox<>( FXCollections.observableArrayList(
            Game.languagePack.getString( "human" ) + " " + Game.languagePack.getString( "player" ),
            Game.languagePack.getString( "computer" )
    ) );
    private final ComboBox<String> chooseColor = new ComboBox<>( FXCollections.observableArrayList(
            Game.languagePack.getString( "white" ),
            Game.languagePack.getString( "black" )
    ) );

    /**
     * Constructor for the new game view.
     */
    public NewGameView()
    {
        setAlignment( Pos.CENTER );
        setVgap( 20 );
        setHgap( 20 );
        setPadding( new Insets( 50 ) );

        chessClockOne.getLabel().setOnScroll(chessClockOne::adjustStartingTime);
        chessClockTwo.getLabel().setOnScroll(chessClockTwo::adjustStartingTime);
        chessClockOne.getLabel().visibleProperty().bind( useClocks.selectedProperty() );
        chessClockTwo.getLabel().visibleProperty().bind( useClocks.selectedProperty() );

        this.add( new Label( Game.languagePack.getString( "startANewGame" ) + ":"), 0,0 );
        this.add( new Label( Game.languagePack.getString( "chooseOpponent" ) + ":" ), 0, 2 );
        this.add( new Label( Game.languagePack.getString( "clocks" ) + ":" ), 0, 4 );
        this.add( chessClockOne.getLabel(), 0, 6);
        this.add( chessClockTwo.getLabel(), 2, 6);
        this.add( chooseOpponent, 2, 2 );
        this.add( btnBack, 0, 9 );
        this.add( settings, 0, 10);
        this.add( lblColor, 0, 3 );
        this.add( useClocks, 2, 4);

        ImageView imgBack = new ImageView(Util.imageUrl("home.png"));
        imgBack.setFitWidth(20);
        imgBack.setFitHeight(20);
        btnBack.setGraphic(imgBack);

        ImageView imgSettings = new ImageView(Util.imageUrl("settings.png"));
        imgSettings.setFitWidth(20);
        imgSettings.setFitHeight(20);
        settings.setGraphic(imgSettings);

        ImageView imgStart = new ImageView(Util.imageUrl("continue.png"));
        imgStart.setFitWidth(20);
        imgStart.setFitHeight(20);
        btnStart.setGraphic(imgStart);
    }

    /**
     * Displays the option to choose a color when playing against the AI.
     *
     * @param bool true to enable
     */
    public void showChooseColor( boolean bool )
    {
        this.getChildren().remove( lblColor );

        if ( bool )
        {
            lblColor.setText( Game.languagePack.getString( "chooseColor" ) + ":" );
            this.add( chooseColor, 2, 3 );
        }
        else
        {
            lblColor.setText( "" );
            this.getChildren().remove( chooseColor );
        }

        this.add( lblColor, 0, 3 );
    }

    /**
     * Displays the start button once all options are set.
     *
     * @param bool true to enable
     */
    public void showStartButton( boolean bool )
    {
        if( btnStart.isVisible() )
            this.getChildren().remove( btnStart );

        if ( bool ) { this.add( btnStart, 2, 9 ); }
        else { this.getChildren().remove( btnStart ); }
    }

    /**
     * Getter method for the return button.
     *
     * @return the return button.
     */
    public Button getBtnBack()
    {
        return btnBack;
    }

    /**
     * Getter method for the start button.
     *
     * @return the start button.
     */
    public Button getBtnStart()
    {
        return btnStart;
    }

    public Button getSettings() {
        return settings;
    }

    public CheckBox getUseClocks()
    {
        return useClocks;
    }

    public ChessClock getChessClockOne() {
        return chessClockOne;
    }

    public ChessClock getChessClockTwo() {
        return chessClockTwo;
    }

    public ComboBox<String> getChooseOpponent() {
        return chooseOpponent;
    }

    public ComboBox<String> getChooseColor() {
        return chooseColor;
    }
}


