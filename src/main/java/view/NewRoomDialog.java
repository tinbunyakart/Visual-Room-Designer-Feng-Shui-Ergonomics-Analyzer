package view;

import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import model.Room;

/**
 * Dialog that asks for the dimensions and budget of a new room and returns the new {@link Room}.
 */
public class NewRoomDialog extends Dialog<Room> {

    /** Smallest allowed room side (cm). */
    public static final double MIN_SIDE = 100;
    /** Largest allowed room side (cm). */
    public static final double MAX_SIDE = 3000;

    private final Spinner<Double> width;
    private final Spinner<Double> height;
    private final Spinner<Double> budget;

    /**
     * Creates the dialog pre-filled with the given values.
     *
     * @param initialWidth  initial width (cm)
     * @param initialHeight initial depth (cm)
     * @param initialBudget initial budget
     */
    public NewRoomDialog(double initialWidth, double initialHeight, double initialBudget) {
        setTitle("New Room");
        setHeaderText("Set up a new room");
        width = Controls.numberSpinner(MIN_SIDE, MAX_SIDE, initialWidth, 10);
        height = Controls.numberSpinner(MIN_SIDE, MAX_SIDE, initialHeight, 10);
        budget = Controls.numberSpinner(0, 100_000_000, initialBudget, 1000);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.addRow(0, new Label("Width (cm)"), width);
        grid.addRow(1, new Label("Depth (cm)"), height);
        grid.addRow(2, new Label("Budget (THB)"), budget);
        Label note = new Label("A typical dorm room is about 400 x 350 cm. Budget 0 means no limit.");
        note.getStyleClass().add("muted");
        note.setWrapText(true);
        note.setMaxWidth(320);
        getDialogPane().setContent(new VBox(12, grid, note));

        ButtonType create = new ButtonType("Create Room", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(create, ButtonType.CANCEL);
        getDialogPane().lookupButton(create).getStyleClass().add("primary");
        setResultConverter(button -> {
            if (button != create) {
                return null;
            }
            Controls.commitText(width);
            Controls.commitText(height);
            Controls.commitText(budget);
            return new Room(width.getValue(), height.getValue(), budget.getValue());
        });
    }
}
