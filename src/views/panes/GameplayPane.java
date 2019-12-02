package views.panes;

import controllers.AudioManager;
import controllers.LevelManager;
import controllers.SceneManager;
import io.Deserializer;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import models.FXGame;
import org.jetbrains.annotations.NotNull;
import views.BigButton;
import views.BigVBox;
import views.GameplayInfoPane;

import java.io.FileNotFoundException;

import static models.Config.TILE_SIZE;

/**
 * Pane for displaying the actual gameplay.
 */
public class GameplayPane extends GamePane {

    private HBox topBar = new HBox(20);
    private VBox canvasContainer = new BigVBox();
    private Canvas gameplayCanvas = new Canvas();
    private HBox bottomBar = new HBox(20);
    private Canvas queueCanvas = new Canvas();
    private Button quitToMenuButton = new BigButton("Quit to menu");

    private FXGame game;

    private final IntegerProperty ticksElapsed = new SimpleIntegerProperty();
    private GameplayInfoPane infoPane = null;

    public GameplayPane() {
        connectComponents();
        styleComponents();
        setCallbacks();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    void connectComponents() {
        // TODO
        canvasContainer.getChildren().add(gameplayCanvas);
        bottomBar.getChildren().addAll(queueCanvas, quitToMenuButton);
        setTop(topBar);
        setCenter(canvasContainer);
        setBottom(bottomBar);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    void styleComponents() {
        // TODO
        bottomBar.getStyleClass().add("bottom-menu");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    void setCallbacks() {
        // TODO
        gameplayCanvas.setOnMouseClicked(this::onCanvasClicked);
        quitToMenuButton.setOnAction(e->{doQuitToMenuAction();});
        setOnKeyPressed(this::onKeyPressed);
    }

    /**
     * Handles events when somewhere on the {@link GameplayPane#gameplayCanvas} is clicked.
     *
     * @param event Event to handle.
     */
    private void onCanvasClicked(MouseEvent event) {
        // TODO
        if (game.hasLost()) return; // do nothing when the game has ended
        int i = (int)(event.getY()/TILE_SIZE); // row-index
        int j = (int)(event.getX()/TILE_SIZE); // col-index
        game.placePipe(i,j);
        if (game.hasWon()) { // has won the game
            AudioManager.getInstance().playSound(AudioManager.SoundRes.WIN);
            Platform.runLater(this::createWinPopup);
        } else {
            AudioManager.getInstance().playSound(AudioManager.SoundRes.MOVE);
        }
        // render the canvas
        game.renderMap(gameplayCanvas);
        game.renderQueue(queueCanvas);
    }

    /**
     * Handles events when a key is pressed.
     *
     * @param event Event to handle.
     */
    private void onKeyPressed(KeyEvent event) {
        // TODO
        if (game.hasWon() || game.hasLost()) return; // do nothing when the game has ended
        switch(event.getCode()) {
            case S: // skip
                game.skipPipe();
                game.renderQueue(queueCanvas);
                break;
            case U: // undo
                game.undoStep();
                game.renderMap(gameplayCanvas);
                game.renderQueue(queueCanvas);
                break;
            default:
                break;
        }
    }

    /**
     * Creates a popup which tells the player they have completed the map.
     */
    private void createWinPopup() {
        // TODO
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm");
        alert.setHeaderText("Level cleared!");
        ButtonType buttonType1 = new ButtonType("Next Map");
        ButtonType buttonType2 = new ButtonType("Return");
        alert.getButtonTypes().setAll(buttonType1, buttonType2);
        ButtonType buttonType3 = alert.showAndWait().orElseThrow(); // get the selected button
        String str = buttonType3.getText();
        if (str.equals("Next Map")) loadNextMap();
        else if (str.equals("Return")) doQuitToMenu();
    }

    /**
     * Loads the next map in the series, or generate a new map if one is not available.
     */
    private void loadNextMap() {
        // TODO
        FXGame newGame = null; // storing the new FX Game
        if (LevelManager.getInstance().getAndSetNextLevel()!=null) // can get the next level
            try {
                newGame = (new Deserializer(LevelManager.getInstance().getCurrentLevelPath())).parseFXGame();
            } catch (FileNotFoundException ex) {
                ex.printStackTrace();
                newGame = null;
            }
        if (newGame == null) newGame = new FXGame(); // create a new game if failed to load the map
        startGame(newGame); // start the new game
    }

    /**
     * Creates a popup which tells the player they have lost the map.
     */
    private void createLosePopup() {
        // TODO
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm");
        alert.setHeaderText("You lose!");
        ButtonType buttonType = new ButtonType("Return");
        alert.getButtonTypes().setAll(buttonType);
        if (((ButtonType)alert.showAndWait().orElseThrow()).getText().equals("Return")) doQuitToMenu();
    }

    /**
     * Creates a popup which prompts the player whether they want to quit.
     */
    private void doQuitToMenuAction() {
        // TODO
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm");
        alert.setHeaderText("Return to menu?");
        alert.setContentText("Game progress will be lost.");
        alert.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        alert.showAndWait();
        if (alert.getResult().equals(ButtonType.OK)) doQuitToMenu();
    }

    /**
     * Go back to the Level Select scene.
     */
    private void doQuitToMenu() {
        // TODO
        endGame(); // also need to end the game
        SceneManager.getInstance().showPane(LevelSelectPane.class);
    }

    /**
     * Starts a new game with the given name.
     *
     * @param game New game to start.
     */
    void startGame(@NotNull FXGame game) {
        // TODO
        if (this.game!=null) endGame(); // when originally some game is played, stop it
        // construct infoPane and add it to topBar
        infoPane = new GameplayInfoPane(LevelManager.getInstance().getCurrentLevelProperty(), ticksElapsed, game.getNumOfSteps(), game.getNumOfUndo());
        topBar.getChildren().add(infoPane);
        HBox.setHgrow(infoPane, Priority.ALWAYS);
        game.addOnTickHandler(()->Platform.runLater(()->ticksElapsed.set(ticksElapsed.get() + 1))); // add tick handler for adding ticksElapsed for every stage
        game.addOnTickHandler(()->Platform.runLater(()->{ // update binded value of infoPane
            topBar.getChildren().remove(infoPane);
            infoPane = new GameplayInfoPane(LevelManager.getInstance().getCurrentLevelProperty(), ticksElapsed, game.getNumOfSteps(), game.getNumOfUndo());
            topBar.getChildren().add(infoPane);
            HBox.setHgrow(infoPane, Priority.ALWAYS);
        }));
        game.addOnFlowHandler(() -> { // add flow handler
            game.updateState();
            game.renderMap(gameplayCanvas);
            if (game.hasLost()) { // play sound and popup when lost the game
                AudioManager.getInstance().playSound(AudioManager.SoundRes.LOSE);
                Platform.runLater(this::createLosePopup);
            }
        });
        game.renderMap(gameplayCanvas);
        game.renderQueue(queueCanvas);
        game.startCountdown(); // start the game
        this.game = game; // reference to the game
    }

    /**
     * Cleans up the currently bound game.
     */
    private void endGame() {
        // TODO
        game.stopCountdown();
        ticksElapsed.set(0);
        topBar.getChildren().remove(infoPane); // remove the infoPane and back to default
        infoPane = null;
        game = null;
    }
}
