package schach.view;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.collections.ObservableList;
import javafx.scene.layout.Pane;
import schach.game.Game;

/**
 * The settings view class which handles the view of the settings.
 *
 *
 * @author Gruppe 18
 *
 */
@SuppressWarnings("PMD.DataClass")
public class SettingsView extends GridPane
{

    private Pane lastPane;
    private final Button btnBack = new Button( "  "+ Game.languagePack.getString( "mainMenu") );
    private final Button btnGame = new Button( "  "+ Game.languagePack.getString( "back") );
    private final CheckBox chooseIfCheck = new CheckBox();
    private final CheckBox chooseIfFlip = new CheckBox();
    private final CheckBox chooseIfMovesVisible = new CheckBox();
    private final CheckBox chooseIfSelectOnePiece = new CheckBox();
    ObservableList<String> chooseLanguageList =
            FXCollections.observableArrayList(
                    "English",
                    "Deutsch",
                    "عربى"
            );
    private final ComboBox<String> chooseLanguage = new ComboBox<>( chooseLanguageList );

    /**
     * Constructor for the settings view.
     */
    public SettingsView()
    {
        setAlignment( Pos.CENTER );
        setVgap( 20 );
        setHgap( 20 );
        setPadding( new Insets( 50 ) );

        this.add( new Label( Game.languagePack.getString( "settings" ) ), 0,0 );
        this.add( new Label( Game.languagePack.getString( "settingShowInCheck" ) + ":" ), 0, 2 );
        this.add( chooseIfCheck, 2, 2 );
        this.add( new Label( Game.languagePack.getString( "settingTurnBoard" ) + ":" ), 0, 3 );
        this.add( chooseIfFlip, 2, 3 );
        this.add( new Label( Game.languagePack.getString( "settingPossibleMoves" ) + ":" ), 0, 4 );
        this.add( chooseIfMovesVisible, 2, 4 );
        this.add( new Label( Game.languagePack.getString( "settingAllowSelectingOne" ) + ":" ), 0, 5 );
        this.add( chooseIfSelectOnePiece, 2, 5 );
        this.add( new Label( Game.languagePack.getString( "settingLanguage" ) + ":" ), 0, 6 );
        this.add( chooseLanguage, 2, 6 );
        this.add( btnGame, 2,8 );
        this.add( btnBack, 0, 8 );

        ImageView imgBack = new ImageView("file:src/main/resources/images/home.png");
        imgBack.setFitWidth(20);
        imgBack.setFitHeight(20);
        btnBack.setGraphic(imgBack);

        ImageView imgHome = new ImageView("file:src/main/resources/images/back.png");
        imgHome.setFitWidth(20);
        imgHome.setFitHeight(15);
        btnGame.setGraphic(imgHome);

        chooseIfCheck.selectedProperty().setValue( Game.settingShowCheck );
        chooseIfFlip.selectedProperty().setValue( Game.settingRotateBoard );
        chooseIfMovesVisible.selectedProperty().setValue( Game.settingHighlightSquares );
        chooseIfSelectOnePiece.selectedProperty().setValue( Game.settingSelectOnePiece );
        chooseLanguage.getSelectionModel().select( Game.languagePack.getLocale().getDisplayLanguage( Game.languagePack.getLocale() ) );
    }

    /**
     * Getter method for the back button.
     *
     * @return the back button
     */
    public Button getBtnBack()
    {
        return btnBack;
    }

    /**
     * Getter method for the start game button.
     *
     * @return the start game button
     */
    public Button getBtnGame()
    {
        return btnGame;
    }

    /**
     * Getter method for the show check checkbox.
     *
     * @return the show check checkbox
     */
    public CheckBox getChooseIfCheck()
    {
        return chooseIfCheck;
    }

    /**
     * Getter method for the rotate board checkbox.
     *
     * @return the rotate board checkbox
     */
    public CheckBox getChooseIfFlip()
    {
        return chooseIfFlip;
    }

    /**
     * Getter method for the highlight movable squares checkbox.
     *
     * @return the highlight movable squares checkbox
     */
    public CheckBox getChooseIfMovesVisible()
    {
        return chooseIfMovesVisible;
    }

    /**
     * Getter method for the select one piece only checkbox.
     *
     * @return the highlight movable squares checkbox
     */
    public CheckBox getChooseIfSelectOnePiece()
    {
        return chooseIfSelectOnePiece;
    }

    /**
     * Getter method for the language combobox.
     *
     * @return the language combobox
     */
    public ComboBox getChooseLanguage()
    {
        return chooseLanguage;
    }

    public Pane getLastPane() {
        return lastPane;
    }

    public void setLastPane(Pane lastPane) {
        this.lastPane = lastPane;
    }
}


