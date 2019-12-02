package views;

import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Label;

import java.time.Duration;

import static java.time.temporal.ChronoUnit.SECONDS;

/**
 * Displays info about the current level being played by the user.
 */
public class GameplayInfoPane extends BigVBox {
    private final Label levelNameLabel = new Label();
    private final Label timerLabel = new Label();
    private final Label numMovesLabel = new Label();
    private final Label numUndoLabel = new Label();

    public GameplayInfoPane(StringProperty levelNameProperty, IntegerProperty timerProperty, IntegerProperty numMovesProperty, IntegerProperty numUndoProperty) {
        // TODO
        bindTo(levelNameProperty, timerProperty, numMovesProperty, numUndoProperty);
        this.getChildren().addAll(levelNameLabel, timerLabel, numMovesLabel, numUndoLabel);
        /*levelNameLabel.setText(levelNameProperty.get());
        timerLabel.setText(String.valueOf(timerProperty.get()));
        numMovesLabel.setText(String.valueOf(numMovesProperty.get()));
        numUndoLabel.setText(String.valueOf(numUndoProperty.get()));*/
    }

    /**
     * @param s Seconds duration
     * @return A string that formats the duration stopwatch style
     */
    private static String format(int s) {
        final var d = Duration.of(s, SECONDS);

        int seconds = d.toSecondsPart();
        int minutes = d.toMinutesPart();

        return String.format("%02d:%02d", minutes, seconds);
        // Uncomment next line for JDK 8
//        return String.format("%02d:%02d:%02d", s / 3600, (s % 3600) / 60, (s % 60));
    }

    /**
     * Binds all properties to their respective UI elements.
     *
     * @param levelNameProperty Level Name Property
     * @param timerProperty Timer Property
     * @param numMovesProperty Number of Moves Property
     * @param numUndoProperty Number of Undoes Property
     */
    private void bindTo(StringProperty levelNameProperty, IntegerProperty timerProperty, IntegerProperty numMovesProperty, IntegerProperty numUndoProperty) {
        // TODO
        levelNameLabel.textProperty().bind(Bindings.createStringBinding(()->(levelNameProperty.get()!=null)?String.format("Level: "+levelNameProperty.get()):String.format("Level: <Generated>")));
        timerLabel.textProperty().bind(Bindings.createStringBinding(()->String.format("Time: "+(String.valueOf(format(timerProperty.get()))))));
        numMovesLabel.textProperty().bind(Bindings.createStringBinding(()->String.format("Moves: "+String.valueOf(numMovesProperty.get()))));
        numUndoLabel.textProperty().bind(Bindings.createStringBinding(()->String.format("Undo Count: "+String.valueOf(numUndoProperty.get()))));
    }
}
