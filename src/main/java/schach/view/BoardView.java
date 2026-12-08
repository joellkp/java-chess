package schach.view;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import schach.Util;
import schach.controller.BoardController;

import schach.game.Board;
import schach.game.ChessClock;
import schach.game.Game;
import schach.game.Move;
import schach.game.Square;
import schach.game.Player;
import schach.pieces.Piece;

/**
 * The board view class which handles the view of a running match.
 *
 *
 * @author Gruppe 18
 *
 */
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public class BoardView extends AnchorPane
{

    private final Button settings = new Button("  "+ Game.languagePack.getString( "settings" ) );
    private final Button exitGame = new Button( "  "+ Game.languagePack.getString( "mainMenu" ) );
    private final Button undo = new Button();
    private final Button redo = new Button();
    private final Button pauseClock = new Button();
    private final Button save = new Button("  "+ Game.languagePack.getString( "save" ) );
    private GridPane squaresPane = new GridPane();
    private final Label statusLabel = new Label();
    private final ListView<Move> history = new ListView<>( FXCollections.observableArrayList() );
    private final ListView<Piece> beaten = new ListView<>( FXCollections.observableArrayList() );

    /**
     * Constructor for the board view.
     */
    public BoardView()
    {
        addButtons();
        addLists();
        addLabels();

        history.getItems().clear();
        beaten.getItems().clear();
    }

    /**
     * Creates the buttons of the view.
     */
    public void addButtons()
    {

        ImageView imgSettings = new ImageView("file:src/main/resources/images/settings.png");
        imgSettings.setFitWidth(20);
        imgSettings.setFitHeight(20);
        settings.setGraphic(imgSettings);

        Util.setLayout( settings, 180, 48 );
        Util.setTranslate( settings, 160, 760 );
        settings.setPrefWidth( 250 );
        settings.setMinWidth( 250 );

        ImageView imgHome = new ImageView("file:src/main/resources/images/home.png");
        imgHome.setFitWidth(20);
        imgHome.setFitHeight(20);
        exitGame.setGraphic(imgHome);

        Util.setLayout( exitGame, 180, 48 );
        Util.setTranslate( exitGame, 470, 760 );
        exitGame.setPrefWidth( 250 );
        exitGame.setMinWidth( 250 );

        ImageView imgUndo = new ImageView("file:src/main/resources/images/left.png");
        imgUndo.setFitWidth(20);
        imgUndo.setFitHeight(20);
        undo.setGraphic(imgUndo);

        Util.setLayout( undo, 922, 48  );
        Util.setTranslate( undo, 210, 340 );
        undo.setMaxWidth( 100 );

        ImageView imgRedo = new ImageView("file:src/main/resources/images/right.png");
        imgRedo.setFitWidth(20);
        imgRedo.setFitHeight(20);
        redo.setGraphic(imgRedo);

        Util.setLayout( redo, 922, 48 );
        Util.setTranslate( redo, 340, 340 );
        redo.setMaxWidth( 100 );

        ImageView imgSave = new ImageView("file:src/main/resources/images/save.png");
        imgSave.setFitWidth(17);
        imgSave.setFitHeight(20);
        save.setGraphic(imgSave);

        Util.setLayout( save, 922, 460 );
        Util.setTranslate( save, 200, 340 );
        save.setMinWidth( 250 );

        getChildren().addAll( settings, exitGame, undo, redo, save );
    }

    /**
     * Creates the lists history and beaten of the view.
     */
    public void addLists()
    {
        String backGroundColor = "-fx-background-color:";
        Util.setLayout( history, 922, 48 );
        Util.setTranslate( history, 200, 30 );
        history.setPrefHeight( 300 );

        history.setOnMouseClicked( BoardController::historyEventHandler);
        history.setCellFactory( stringListView -> new ListCell<Move>()
        {
            @Override
            protected void updateItem( Move move, boolean empty )
            {
                super.updateItem( move, empty );
                if ( !empty )
                {
                    setText( Util.moveToInput( move ) );
                    if ( Game.currentMatch.getRedoableMoves().contains( move ) )
                    {
                        setStyle( backGroundColor + "#c1bbb9;" );
                        setDisable( false );
                    }
                    else if ( Game.currentMatch.getHistory().contains( move ))
                    {
                        setStyle( backGroundColor + ( move.isPlayerColor() ? "#5F91F0;" : "#85A9EF") );
                        setDisable( !Game.currentMatch.getTurn().isHuman() );
                    }
                }
                else
                {
                    setText( null );
                    setStyle( backGroundColor + "transparent;" );
                }
            }
        } );

        beaten.setStyle(
                "-fx-border-width: 5;" +
                "-fx-border-color: black"
        );

        history.setStyle(
                "-fx-border-width: 5;" +
                        "-fx-border-color: black"
        );

        Util.setLayout( beaten, 922, 460 );
        Util.setTranslate( beaten, 200, 20 );
        beaten.setPrefHeight( 300 );

        beaten.setCellFactory( stringListView -> new ListCell<Piece>()
        {
            @Override
            protected void updateItem( Piece piece, boolean empty )
            {
                super.updateItem( piece, empty );

                setText( empty ? null : piece.getClass().getSimpleName() );
                if ( !empty ) { setStyle( backGroundColor + ( piece.isColor() ? "#5F91F0;" : "#85A9EF")); }
                else
                {
                    setText( null );
                    setStyle( backGroundColor + "transparent;" );
                }
            }
        } );

        getChildren().addAll( history, beaten );
    }

    /**
     * Creates the labels of the view.
     */
    public void addLabels()
    {
        for (int i = 1; i <= 8; i++) {
            Label lbl = new Label("" + i + "");
            Util.setLayout(lbl, 280, 780 - i * 80);
            getChildren().add(lbl);
        }

        for (int i = 0; i <= 8; i++) {
            Label lbl = new Label("" + Util.numToChar(i) + "");
            Util.setLayout(lbl, 340+ i * 80, 760 );
            getChildren().add(lbl);
        }

        Label beatenLabel = new Label( Game.languagePack.getString( "beaten" ) );
        Util.setLayout(beatenLabel, 922, 450 );
        beatenLabel.setTranslateX( 200 );

        Label historyLabel = new Label( Game.languagePack.getString( "history" ) );
        Util.setLayout(historyLabel, 922, 48 );
        historyLabel.setTranslateX( 200 );

        Util.setLayout( statusLabel, 380, 40 );
        statusLabel.translateXProperty().bind(squaresPane.translateXProperty());
        statusLabel.visibleProperty().setValue( false );

        getChildren().addAll( beatenLabel, historyLabel, statusLabel );
    }

    /**
     * Creates a gridpane with the buttons to draw the board.
     *
     * @return button gridpane
     */
    public GridPane drawBoard()
    {
        int playerSide = 7;
        if ( Game.settingRotateBoard )
        {
            playerSide = Game.currentMatch.getTurn().isColor() ? 0 : 7;
            if ( Game.useClocks )
            {
                if ( Game.currentMatch.getTurn() == Game.currentMatch.getPlayerOne() )
                {
                    Game.currentMatch.getPlayerOne().getChessClock().setLayoutY(720);
                    Game.currentMatch.getPlayerTwo().getChessClock().setLayoutY(115);
                }
                else
                {
                    Game.currentMatch.getPlayerOne().getChessClock().setLayoutY(115);
                    Game.currentMatch.getPlayerTwo().getChessClock().setLayoutY(720);
                }
            }
        }

        GridPane grid = new GridPane();
        grid.setStyle(
                "-fx-border-color: black;" +
                        "-fx-border-width: 5;"
        );

        grid.setMaxSize( 650, 650 );
        grid.setMinSize( 650, 650 );
        grid.setLayoutX( 300 );
        grid.setLayoutY( 110 );
        grid.setPrefSize(650, 650);
        grid.setPrefHeight( 820 );
        grid.setPrefWidth( 300 );

        for (int y = Board.SQUARES.length-1; y >= 0; y-- )
        {
            for ( int x = 0; x < Board.SQUARES[y].length; x++ )
            {
                grid.add( createButton( Board.SQUARES[x][y] ), x, Math.abs(playerSide - y) );
            }
        }

        return grid;
    }

    /**
     * Redraws the board and replaces the node of the gridPane.
     */
    public void redrawBoard() throws NullPointerException
    {
        GridPane newGrid = drawBoard();
        getChildren().set( getChildren().indexOf( squaresPane ), newGrid );
        squaresPane = newGrid;

        if ( BoardController.selectedSquare != null && Game.settingHighlightSquares )
            drawHighLights( BoardController.selectedSquare );
    }

    /**
     * Draws the chessclocks for both players and adds them to the board view.
     */
    public void drawChessClocks()
    {
        ChessClock clockOne = createClock( Game.currentMatch.getPlayerOne() );
        ChessClock clockTwo = createClock( Game.currentMatch.getPlayerTwo() );
        Util.setLayout( clockOne, 145, 115 );
        Util.setLayout( clockTwo, 145, 720);

        Util.setLayout( pauseClock, 145, 400  );
        pauseClock.setMaxWidth( 50 );
        pauseClock.setMaxHeight( 20 );
        ImageView imgPause = new ImageView("file:src/main/resources/images/pause.png");
        imgPause.setFitWidth(20);
        imgPause.setFitHeight(20);
        pauseClock.setGraphic(imgPause);

        clockOne.setStyle(
                "-fx-border-color: black;" +
                "-fx-padding: 5;" +
                "-fx-border-width: 2;"+
                "-fx-background-color: white;"
        );
        clockTwo.setStyle(
                "-fx-border-color: black;"+
                "-fx-padding: 5;" +
                "-fx-border-width: 2;"+
                "-fx-background-color: white;"
        );

        getChildren().addAll( clockOne, clockTwo, pauseClock );
    }

    /**
     * Draws movable squares for a piece if setting is enabled.
     *
     * @param square The selected square the piece is standing on
     */
    public void drawHighLights( Square square )
    {
        DropShadow shadow = new DropShadow();
        shadow.setColor( Color.RED );

        for ( Square sq : square.getPiece().getMovableFields(Board.SQUARES) )
        {
            for ( Node nd : squaresPane.getChildren() )
            {
                Button btn = ( Button ) nd;
                if ( btn.getId().equals(sq.getX() + " " + sq.getY()) )
                {
                    if ( sq.isEmpty() )
                    {
                        btn.setText( "X" );
                        btn.setTextFill( Color.RED );
                    }
                    else { btn.getGraphic().setEffect( shadow ); }
                }
            }
        }
    }

    /**
     * Updates the history and beaten lists and checks for the game status after a move is executed.
     *
     * @param move the executed move
     */
    public void update( Move move )
    {
        history.getItems().add( move );

        if ( move.getToBeBeatenPiece() != null )
            beaten.getItems().add( move.getToBeBeatenPiece() );

        Game.currentMatch.determineGameStatus();
        handleStatus( Game.currentMatch.getStatus() );
        redrawBoard();
    }

    /**
     * Handles the game status and displays a message corresponding to the status and ends the game if status
     * is checkmate or draw.
     *
     * @param status the status to be handled
     */
    public void handleStatus( int status )
    {
        String colorKey = Game.currentMatch.getTurn().isColor() ? "black" : "white";

        switch ( status )
        {
            case 1:
                if ( Game.settingShowCheck )
                {
                    statusLabel.setText( Game.languagePack.getString( "player" ) + " " + Game.languagePack.getString( colorKey )
                            + " " + Game.languagePack.getString( "check" ));
                    statusLabel.visibleProperty().setValue( true );
                }
                break;
            case 2:
                statusLabel.setText( Game.languagePack.getString( "player" ) + " " + Game.languagePack.getString( !Game.currentMatch.getTurn().isColor() ? "black" : "white" )
                        + " " + Game.languagePack.getString( "checkmate" ));
                statusLabel.visibleProperty().setValue( true );
                Game.currentMatch.active = false;
                break;
            case 3:
                statusLabel.setText( Game.languagePack.getString( "draw" ) );
                statusLabel.visibleProperty().setValue( true );
                Game.currentMatch.active = false;
                break;
            default:
                statusLabel.visibleProperty().setValue( false );
                break;
        }
    }

    /**
     * Creates a square button for a board square.
     *
     * @param square the board square
     * @return the created button
     */
    public Button createButton( Square square )
    {
        Button button = new Button();

        if ( !square.isEmpty() )
        {
            ImageView img = new ImageView(Util.getImage(square.getPiece()));
            img.setFitWidth(60);
            img.setFitHeight(60);
            button.setGraphic(img);
            DropShadow shadow = new DropShadow();
            shadow.setColor(Color.YELLOW);

            if ( BoardController.selectedSquare != null && BoardController.selectedSquare.equals(square) )
                img.setEffect(shadow);

            button.addEventHandler( MouseEvent.MOUSE_CLICKED,
                    new EventHandler<MouseEvent>()
                    {
                @Override public void handle( MouseEvent e )
                {
                    img.setEffect(shadow);
                }
            } );
        }

        button.addEventHandler( MouseEvent.MOUSE_ENTERED,
                new EventHandler<MouseEvent>()
                {
                    @Override public void handle( MouseEvent e )
                    {
                        DropShadow shadow = new DropShadow();
                        button.setEffect( shadow );
                        button.setStyle( "-fx-background-color:" + ( square.isColor() ? "#5F91F0;" : "#85A9EF" ) );
                    }
                } );
        //Removing the shadow when the mouse cursor is off
        button.addEventHandler( MouseEvent.MOUSE_EXITED,
                new EventHandler<MouseEvent>()
                {
                    @Override public void handle( MouseEvent e )
                    {
                        button.setEffect( null );
                        button.setStyle( "-fx-opacity: 1;" + "-fx-background-radius: 0;" + "-fx-background-color: "
                                + ( square.isColor() ? "#484848;" : "white;" )) ;
                    }
                });

        button.setMinSize( 80, 80 );
        button.setPrefSize( 80, 80 );
        button.setStyle( "-fx-opacity: 1;" + "-fx-background-radius: 0;" + "-fx-background-color: "
                + ( square.isColor() ? "#484848;" : "white;" ) );
        button.setId( square.getX() + " " + square.getY() );
        button.setOnAction( BoardController::squareButton );

        if ( !Game.currentMatch.active )
            button.setDisable( true );

        return button;
    }

    /**
     * Adjusts a player's chessclock for the GUI and adds a changed listener once the timer hits 0.
     *
     * @param player the player of the chessclock
     * @return the adjusted chessclock
     */
    public ChessClock createClock( Player player )
    {
        ChessClock clock = player.getChessClock();
        clock.endedProperty().addListener(new ChangeListener<Boolean>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> observableValue, Boolean before, Boolean now)
            {
                if ( now )
                {
                    statusLabel.setText( Game.languagePack.getString( "timerEnd" )
                            + " " + Game.languagePack.getString( "player" )
                            + " " + Game.languagePack.getString( !Game.currentMatch.getTurn().isColor() ? "black" : "white" )
                            + " " + Game.languagePack.getString( "checkmate" ));
                }
                else { statusLabel.setText(" "); }

                statusLabel.visibleProperty().setValue( now );
                Game.currentMatch.active = !now;
                redrawBoard();
            }
        } );
        return clock;
    }

    /**
     * Resets the history and beaten list.
     */
    public void reset()
    {
        history.getItems().clear();
        beaten.getItems().clear();
        statusLabel.visibleProperty().setValue( false );
        if ( Game.useClocks && Game.currentMatch != null )
        {
            Game.currentMatch.getPlayerOne().getChessClock().stop();
            Game.currentMatch.getPlayerTwo().getChessClock().stop();
            getChildren().remove(Game.currentMatch.getPlayerOne().getChessClock());
            getChildren().remove(Game.currentMatch.getPlayerTwo().getChessClock());
        }
    }

    /**
     * Getter method for the settings button.
     *
     * @return the settings button
     */
    public Button getBtnSettings ()
    {
        return settings;
    }

    /**
     * Getter method for the exit button.
     *
     * @return the exit button
     */
    public Button getBtnExitGame ()
    {
        return exitGame;
    }

    /**
     * Getter method for the undo button.
     *
     * @return the undo button
     */
    public Button getUndo ()
    {
        return undo;
    }

    /**
     * Getter method for the redo button.
     *
     * @return the redo button
     */
    public Button getRedo ()
    {
        return redo;
    }

    public Button getPauseClock() {
        return pauseClock;
    }

    public Button getSave() {
        return save;
    }

    /**
     * Getter method for the button pane.
     *
     * @return the button pane
     */
    public GridPane getSquaresPane()
    {
        return squaresPane;
    }

    /**
     * Setter method for the button pane.
     *
     * @param squaresPane the new button pane
     */
    public void setSquaresPane( GridPane squaresPane )
    {
        this.squaresPane = squaresPane;
    }

    public Label getStatusLabel() {
        return statusLabel;
    }

    public ListView<Move> getHistory() {
        return history;
    }

    public ListView<Piece> getBeaten() {
        return beaten;
    }
}
