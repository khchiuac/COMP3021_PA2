package views;

import controllers.Renderer;
import io.Deserializer;
import io.GameProperties;
import io.Serializer;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;
import models.exceptions.InvalidMapException;
import models.map.cells.Cell;
import models.map.cells.FillableCell;
import models.map.cells.TerminationCell;
import models.map.cells.Wall;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import util.Coordinate;
import util.Direction;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Optional;

import static models.Config.TILE_SIZE;

public class LevelEditorCanvas extends Canvas {

    private static final String MSG_MISSING_SOURCE = "Source tile is missing!";
    private static final String MSG_MISSING_SINK = "Sink tile is missing!";
    private static final String MSG_BAD_DIMS = "Map size must be at least 2x2!";
    private static final String MSG_BAD_DELAY = "Delay must be a positive value!";
    private static final String MSG_SOURCE_TO_WALL = "Source tile is blocked by a wall!";
    private static final String MSG_SINK_TO_WALL = "Sink tile is blocked by a wall!";

    private GameProperties gameProp;

    @Nullable
    private TerminationCell sourceCell;
    @Nullable
    private TerminationCell sinkCell;

    public LevelEditorCanvas(int rows, int cols, int delay) {
        super();

        resetMap(rows, cols, delay);
    }

    /**
     * Changes the attributes of this canvas.
     *
     * @param rows  Number of rows.
     * @param cols  Number of columns.
     * @param delay Amount of delay.
     */
    public void changeAttributes(int rows, int cols, int delay) {
        resetMap(rows, cols, delay);
    }

    /**
     * Resets the map with the given attributes.
     *
     * @param rows  Number of rows.
     * @param cols  Number of columns.
     * @param delay Amount of delay.
     */
    private void resetMap(int rows, int cols, int delay) {
        // TODO
        // reset source and sink cell
        sourceCell = null;
        sinkCell = null;
        // get a new Game Property with rows, cols and delay
        gameProp = new GameProperties(rows, cols);
        gameProp.delay = delay;
        for (int i=0; i<rows; ++i) {
            for (int j=0; j<cols; ++j) {
                if (i==0 || i==rows-1 || j==0 || j==cols-1) { // walls on the boundary
                    gameProp.cells[i][j] = new Wall(new Coordinate(i,j));
                }
                else { // empty fillable cells
                    gameProp.cells[i][j] = new FillableCell(new Coordinate(i,j));
                }
            }
        }
        // render the canvas
        renderCanvas();
    }

    /**
     * Renders the canvas.
     */
    private void renderCanvas() {
        Platform.runLater(() -> Renderer.renderMap(this, gameProp.cells));
    }

    /**
     * Sets a tile on the map.
     * <p>
     * Hint:
     * You may need to check/compute some attribute in order to create the new {@link Cell} object.
     *
     * @param sel Selected {@link CellSelection}.
     * @param x   X-coordinate relative to the canvas.
     * @param y   Y-coordinate relative to the canvas.
     */
    public void setTile(@NotNull CellSelection sel, double x, double y) {
        // TODO
        Cell currentCell = null;
        int i = (int) (y/TILE_SIZE); // row-index
        int j = (int) (x/TILE_SIZE); // col-index
        if ((i==0 || i==gameProp.rows-1) && (j==0 || j==gameProp.cols-1)) return; // no change on four corners will be allowed
        switch(sel) {
            case WALL: // want to set a wall
                if (i<0 || i>gameProp.rows-1 || j<0 || j>gameProp.cols-1) return; // check whether the coordinate is inside the canvas
                currentCell = new Wall(new Coordinate(i, j));
                break;
            case CELL: // want to set a cell (actually FillableCell with no pipe)
                if (i<0 || i>gameProp.rows-1 || j<0 || j>gameProp.cols-1) return; // check whether the coordinate is inside the canvas
                currentCell = new FillableCell(new Coordinate(i, j));
                break;
            case TERMINATION_CELL:
                if (i<0 || i>gameProp.rows-1 || j<0 || j>gameProp.cols-1) return; // check whether the coordinate is inside the canvas
                TerminationCell.Type currentType = (i==0 || i==gameProp.rows-1 || j==0 || j==gameProp.cols-1)?TerminationCell.Type.SINK:TerminationCell.Type.SOURCE; // determine the type of the terminationcell
                Direction currentDirection = null;
                switch(currentType) { // different ways of checking direction
                    case SOURCE:
                        currentDirection = (sourceCell==null)?Direction.UP:sourceCell.pointingTo; // default direction is UP
                        break;
                    case SINK:
                        if (i==0) currentDirection = Direction.DOWN;
                        else if (i==gameProp.rows-1) currentDirection = Direction.UP;
                        else if (j==0) currentDirection = Direction.RIGHT;
                        else currentDirection = Direction.LEFT; // j==gameProp.cols-1
                        break;
                }
                currentCell = new TerminationCell(new Coordinate(i,j), currentDirection, currentType);
            default:
                break;
        }
        setTileByMapCoord(currentCell); // set the cell onto the map
    }

    /**
     * Sets a tile on the map.
     * <p>
     * Hint:
     * You will need to make sure that there is only one source/sink cells in the map.
     *
     * @param cell The {@link Cell} object to set.
     */
    private void setTileByMapCoord(@NotNull Cell cell) {
        // TODO
        if (cell instanceof TerminationCell) { // the cell is source or sink
            switch(((TerminationCell)cell).type) {
                case SOURCE:
                    sourceCell = (TerminationCell)cell; // set the sourceCell when don't have one
                    break;
                case SINK:
                    sinkCell = (TerminationCell)cell; // set the sinkCell when don't have one
                    break;
                default: // no use here
                    break;
            }
        }
        Coordinate currentCoord = cell.coord; // when no special case (more than 1 source/sink) happens
        if (gameProp.cells[currentCoord.row][currentCoord.col] instanceof TerminationCell && !(cell instanceof TerminationCell)) { // reset either sourceCell or sinkCell
            switch(((TerminationCell)gameProp.cells[currentCoord.row][currentCoord.col]).type) {
                case SOURCE:
                    sourceCell = null;
                    break;
                case SINK:
                    sinkCell = null;
                    break;
                default: // no use here
                    break;
            }
        }
        gameProp.cells[currentCoord.row][currentCoord.col] = cell;
        // render the canvas
        renderCanvas();
    }

    /**
     * Toggles the rotation of the source tile clockwise.
     */
    public void toggleSourceTileRotation() {
        // TODO
        if (sourceCell==null) return; // check whether the source tile exists
        Direction newDirection = sourceCell.pointingTo.rotateCW(); // get the new direction of the source
        sourceCell = new TerminationCell(sourceCell.coord, newDirection, sourceCell.type);
        gameProp.cells[sourceCell.coord.row][sourceCell.coord.col] = sourceCell;
        // render the canvas
        renderCanvas();
    }

    /**
     * Loads a map from a file.
     * <p>
     * Prompts the player if they want to discard the changes, displays the file chooser prompt, and loads the file.
     *
     * @return {@code true} if the file is loaded successfully.
     */
    public boolean loadFromFile() {
        // TODO
        // create the Prompt
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm");
        alert.setHeaderText("Load a map from file?");
        alert.setContentText("Current map contents will be lost.");
        alert.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        alert.showAndWait();
        if (alert.getResult().equals(ButtonType.CANCEL)) return false; // do nothing hen cancel to load file
        File file = getTargetLoadFile();
        return ((file != null) && (loadFromFile(file.toPath()))); // if file is not empty try to load file
    }

    /**
     * Prompts the user for the file to load.
     * <p>
     * Hint:
     * Use {@link FileChooser} and {@link FileChooser#setSelectedExtensionFilter(FileChooser.ExtensionFilter)}.
     *
     * @return {@link File} to load, or {@code null} if the operation is canceled.
     */
    @Nullable
    private File getTargetLoadFile() {
        // TODO
        FileChooser fc = new FileChooser();
        fc.setSelectedExtensionFilter(new FileChooser.ExtensionFilter("Map File", Collections.singletonList("*.map")));
        return fc.showOpenDialog(null);
    }

    /**
     * Loads the file from the given path and replaces the current {@link LevelEditorCanvas#gameProp}.
     * <p>
     * Hint:
     * You should handle any exceptions which arise from loading in this method.
     *
     * @param path Path to load the file from.
     * @return {@code true} if the file is loaded successfully, {@code false} otherwise.
     */
    private boolean loadFromFile(@NotNull Path path) {
        // TODO
        // reset 2 Termination cells
        sourceCell = null;
        sinkCell = null;
        try {
            gameProp = (new Deserializer(path)).parseGameFile(); // get the game property from the file
            for (int i=0; i<gameProp.rows; ++i) {
                for (int j=0; j<gameProp.cols; ++j) {
                    // check only one source
                    if (gameProp.cells[i][j] instanceof TerminationCell) {
                        TerminationCell currentTerminationCell = (TerminationCell)gameProp.cells[i][j];
                        if (i==0 || i==gameProp.rows-1 || j==0 || j==gameProp.cols-1) { // sink
                            if (this.sinkCell != null) // already have a sink
                                throw new InvalidMapException("Map contains more than 1 sink!");
                            this.sinkCell = currentTerminationCell;
                        }
                        else { // source
                            if (this.sourceCell != null)
                                throw new InvalidMapException("Map contains more than 1 source!");
                            this.sourceCell = currentTerminationCell;
                        }
                    }
                }
            }
            // render the canvas
            renderCanvas();
            return true;
        } catch (FileNotFoundException|InvalidMapException fileNotFoundException) { // two kinds of exception possible
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Cannot load map from file!");
            alert.setContentText(fileNotFoundException.getMessage());
            alert.showAndWait();
            return false;
        }
        //return false;
    }

    /**
     * Checks the validity of the map, prompts the player for the target save directory, and saves the file.
     */
    public void saveToFile() {
        // TODO
        if (checkValidity().isPresent()) { // prompt the player when the map is not valid
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Map validity check failed!");
            alert.setContentText(checkValidity().get());
            alert.showAndWait();
            return;
        }
        File file = getTargetSaveDirectory(); // prompt the directory when valid map
        if (file != null) exportToFile(file.toPath()); // save the file if directory not null
    }

    /**
     * Prompts the user for the directory and filename to save as.
     * <p>
     * Hint:
     * Use {@link FileChooser} and {@link FileChooser#setSelectedExtensionFilter(FileChooser.ExtensionFilter)}.
     *
     * @return {@link File} to save to, or {@code null} if the operation is canceled.
     */
    @Nullable
    private File getTargetSaveDirectory() {
        // TODO
        FileChooser fc = new FileChooser();
        fc.setSelectedExtensionFilter(new FileChooser.ExtensionFilter("Map File", Collections.singletonList("*.map")));
        return fc.showSaveDialog(null);
    }

    /**
     * Exports the current map to a file.
     * <p>
     * Hint:
     * You should handle any exceptions which arise from saving in this method.
     *
     * @param p Path to export to.
     */
    private void exportToFile(@NotNull Path p) {
        // TODO
        Serializer serializer = new Serializer(p); // create a serializer
        try {
            serializer.serializeGameProp(gameProp);
        } catch (IOException ex) { // show prompt when exception
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Cannot save map to file!");
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * Checks whether the current map and its properties are valid.
     * <p>
     * Hint:
     * You should check for the following conditions:
     * <ul>
     * <li>Source cell is present</li>
     * <li>Sink cell is present</li>
     * <li>Minimum map size is 2x2</li>
     * <li>Flow delay is at least 1</li>
     * <li>Source/Sink tiles are not blocked by walls</li>
     * </ul>
     *
     * @return {@link Optional} containing the error message, or an empty {@link Optional} if the map is valid.
     */
    private Optional<String> checkValidity() {
        // TODO
        // String messageString = "";
        if (sourceCell==null) return Optional.of(MSG_MISSING_SOURCE); // check whether source cell is present
        if (sinkCell==null) return Optional.of(MSG_MISSING_SINK); // check whether sink cell is present
        if (getNumOfRows()<2 || getNumOfCols()<2) return Optional.of(MSG_BAD_DIMS); // check whether map size >= 2*2
        if (getAmountOfDelay()<1) return Optional.of(MSG_BAD_DELAY); // check whether the flow delay is at least 1
        Coordinate sourcePointCoord = sourceCell.coord.add(sourceCell.pointingTo.getOffset());
        if (gameProp.cells[sourcePointCoord.row][sourcePointCoord.col] instanceof Wall) return Optional.of(MSG_SOURCE_TO_WALL); // check whether the source tile is blocked by walls
        Coordinate sinkPointCoord = sinkCell.coord.add(sinkCell.pointingTo.getOffset());
        if (gameProp.cells[sinkPointCoord.row][sinkPointCoord.col] instanceof Wall) return Optional.of(MSG_SINK_TO_WALL); // check whether the sink tile is blocked by walls
        return Optional.empty();
    }

    public int getNumOfRows() {
        return gameProp.rows;
    }

    public int getNumOfCols() {
        return gameProp.cols;
    }

    public int getAmountOfDelay() {
        return gameProp.delay;
    }

    public void setAmountOfDelay(int delay) {
        gameProp.delay = delay;
    }

    public enum CellSelection {
        WALL("Wall"),
        CELL("Cell"),
        TERMINATION_CELL("Source/Sink");

        private String text;

        CellSelection(@NotNull String text) {
            this.text = text;
        }

        @Override
        public String toString() {
            return text;
        }
    }
}
