package schach.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import schach.game.Game;

/**
 * The main menu view class which handles the view of the main menu.
 *
 *
 * @author Gruppe 18
 *
 */
public class MainMenuView extends VBox
{

    private final Button newGame = new Button( "  "+ Game.languagePack.getString( "newGame" ) );
    private final Button loadGame = new Button( "  "+ Game.languagePack.getString( "load" ) );
    private final Button settings = new Button( "  "+ Game.languagePack.getString( "settings" ) );

    /**
     * Constructor for the main menu view.
     */
    public MainMenuView()
    {
        setAlignment( Pos.CENTER );
        setSpacing( 10 );
        Label lblTitle = new Label( Game.languagePack.getString( "chess" ) );

        lblTitle.setStyle(
                "-fx-font-size: 70px;"
        );

        Label lblSpace = new Label("");

        ImageView imgLoad = new ImageView("file:src/main/resources/images/save.png");
        imgLoad.setFitWidth(17);
        imgLoad.setFitHeight(20);
        loadGame.setGraphic(imgLoad);

        ImageView imgSettings = new ImageView("file:src/main/resources/images/settings.png");
        imgSettings.setFitWidth(20);
        imgSettings.setFitHeight(20);
        settings.setGraphic(imgSettings);

        ImageView imgNew = new ImageView("file:src/main/resources/images/BlackQueen.png");
        imgNew.setFitWidth(20);
        imgNew.setFitHeight(20);
        newGame.setGraphic(imgNew);

        getChildren().addAll( lblTitle,lblSpace, newGame, loadGame, settings );
    }

    /**
     * Getter method for the new game button.
     *
     * @return the new game button
     */
    public Button getNewGame() {
        return newGame;
    }

    public Button getLoadGame() {
        return loadGame;
    }

    public Button getSettings() {
        return settings;
    }
}