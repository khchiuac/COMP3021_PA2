package views.panes;

import controllers.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import models.Config;
import models.FXGame;
import models.FlowTimer;
import views.*;

import java.util.Arrays;

import static models.Config.LIST_CELL_HEIGHT;

/**
 * Pane for the Level Editor.
 */
public class LevelEditorPane extends GamePane {

    private final LevelEditorCanvas levelEditor = new LevelEditorCanvas(FXGame.getDefaultRows(), FXGame.getDefaultCols(), FlowTimer.getDefaultDelay());
    private final VBox leftContainer = new SideMenuVBox();

    private final Button returnButton = new BigButton("Return");

    private Label rowText = new Label("Rows");
    private NumberTextField rowField = new NumberTextField(String.valueOf(levelEditor.getNumOfRows()));
    private BorderPane rowBox = new BorderPane(null, null, rowField, null, rowText);

    private Label colText = new Label("Columns");
    private NumberTextField colField = new NumberTextField(String.valueOf(levelEditor.getNumOfCols()));
    private BorderPane colBox = new BorderPane(null, null, colField, null, colText);

    private Button newGridButton = new BigButton("New Grid");

    private Label delayText = new Label("Delay");
    private NumberTextField delayField = new NumberTextField(String.valueOf(levelEditor.getAmountOfDelay()));
    private BorderPane delayBox = new BorderPane(null, null, delayField, null, delayText);

    private ObservableList<LevelEditorCanvas.CellSelection> cellList = FXCollections.observableList(Arrays.asList(LevelEditorCanvas.CellSelection.values()));
    private ListView<LevelEditorCanvas.CellSelection> selectedCell = new ListView<>();

    private Button toggleRotationButton = new BigButton("Toggle Source Rotation");
    private Button loadButton = new BigButton("Load");
    private Button saveButton = new BigButton("Save As");

    private VBox centerContainer = new BigVBox();

    public LevelEditorPane() {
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
        selectedCell.setItems(cellList);
        selectedCell.getSelectionModel().select(0); // by default Wall is selected
        leftContainer.getChildren().addAll(returnButton, rowBox, colBox, newGridButton, delayBox, selectedCell, toggleRotationButton, loadButton, saveButton);
        centerContainer.getChildren().add(levelEditor);
        this.setLeft(leftContainer);
        this.setCenter(centerContainer);
    }

    /**
     * {@inheritDoc}
     *
     * {@link LevelEditorPane#selectedCell} should have cell heights of {@link Config#LIST_CELL_HEIGHT}.
     */
    @Override
    void styleComponents() {
        // TODO
        selectedCell.setFixedCellSize(LIST_CELL_HEIGHT);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    void setCallbacks() {
        // TODO
        levelEditor.setOnMouseClicked(e->{levelEditor.setTile(selectedCell.getSelectionModel().getSelectedItem(), e.getX(), e.getY());});
        returnButton.setOnAction(e->{SceneManager.getInstance().showPane(MainMenuPane.class);});
        newGridButton.setOnAction(e->{levelEditor.changeAttributes(rowField.getValue(), colField.getValue(), delayField.getValue());});
        delayField.setOnAction(e->{levelEditor.setAmountOfDelay(delayField.getValue());});
        toggleRotationButton.setOnAction(e->{levelEditor.toggleSourceTileRotation();});
        loadButton.setOnAction(e->{
            if (levelEditor.loadFromFile()) { // can load from file, change row, col, delay
                rowField.setText(String.valueOf(levelEditor.getNumOfRows()));
                colField.setText(String.valueOf(levelEditor.getNumOfCols()));
                delayField.setText(String.valueOf(levelEditor.getAmountOfDelay()));
            }
        });
        saveButton.setOnAction(e->{levelEditor.saveToFile();});
    }
}
