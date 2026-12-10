package view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Furniture;
import model.RoomObject;
import model.RoomStructure;
import model.RuleViolation;

/**
 * The right-hand inspector with three cards:
 * <ol>
 *   <li><b>Selected object:</b> name, width, depth, price, rotation, and Rotate / Delete buttons;</li>
 *   <li><b>Room:</b> dimensions, budget and total cost;</li>
 *   <li><b>Analysis:</b> Analyze button, score bar, and the list of violations.</li>
 * </ol>
 * The panel only displays values and exposes its controls; {@code controller.InspectorController}
 * reacts to edits.
 */
public class InspectorPanel extends VBox {

    private final Label objectType = new Label();
    private final Label noSelection = new Label("Select an object on the canvas, or add one from the palette.");
    private final TextField nameField = new TextField();
    private final Spinner<Double> widthSpinner = Controls.numberSpinner(10, NewRoomDialog.MAX_SIDE, 100, 5);
    private final Spinner<Double> heightSpinner = Controls.numberSpinner(5, NewRoomDialog.MAX_SIDE, 100, 5);
    private final Spinner<Double> priceSpinner = Controls.numberSpinner(0, 10_000_000, 0, 100);
    private final Label rotationLabel = new Label();
    private final Button rotateButton = new Button("Rotate 90°");
    private final Button deleteButton = new Button("Delete Object");
    private final GridPane objectForm = new GridPane();
    private final HBox objectActions;

    private final Label roomSize = new Label();
    private final Spinner<Double> budgetSpinner = Controls.numberSpinner(0, 100_000_000, 0, 1000);
    private final Label totalCost = new Label();

    private final Button analyzeButton = new Button("Analyze Room");
    private final ScoreIndicator scoreIndicator = new ScoreIndicator();
    private final ListView<RuleViolation> violationList = new ListView<>();

    /**
     * Builds the inspector.
     */
    public InspectorPanel() {
        getStyleClass().addAll("side-panel", "inspector");
        setSpacing(14);
        setPrefWidth(340);
        setMinWidth(300);

        rotateButton.getStyleClass().add("secondary");
        deleteButton.getStyleClass().add("danger");
        analyzeButton.getStyleClass().add("primary");
        analyzeButton.setMaxWidth(Double.MAX_VALUE);
        noSelection.getStyleClass().add("muted");
        noSelection.setWrapText(true);
        objectType.getStyleClass().add("type-chip");

        configureForm(objectForm);
        addRow(objectForm, 0, "Name", nameField);
        addRow(objectForm, 1, "Width (cm)", widthSpinner);
        addRow(objectForm, 2, "Depth (cm)", heightSpinner);
        addRow(objectForm, 3, "Price (THB)", priceSpinner);
        addRow(objectForm, 4, "Rotation", rotationLabel);
        rotateButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(rotateButton, Priority.ALWAYS);
        HBox.setHgrow(deleteButton, Priority.ALWAYS);
        objectActions = new HBox(8, rotateButton, deleteButton);
        VBox objectCard = card("Selected Object", objectType, noSelection, objectForm, objectActions);

        GridPane roomForm = new GridPane();
        configureForm(roomForm);
        addRow(roomForm, 0, "Size", roomSize);
        addRow(roomForm, 1, "Budget (THB)", budgetSpinner);
        addRow(roomForm, 2, "Total cost", totalCost);
        VBox roomCard = card("Room", roomForm);

        violationList.setCellFactory(list -> new ViolationCell());
        violationList.setPlaceholder(new Label("No issues found. Nice layout!"));
        violationList.setPrefHeight(280);
        violationList.getStyleClass().add("violation-list");
        VBox.setVgrow(violationList, Priority.ALWAYS);
        Label listHint = new Label("Click an issue to highlight it on the plan.");
        listHint.getStyleClass().add("muted");
        VBox analysisCard = card("Analysis", analyzeButton, scoreIndicator, listHint, violationList);
        VBox.setVgrow(analysisCard, Priority.ALWAYS);

        getChildren().addAll(objectCard, roomCard, analysisCard);
        showObject(null);
    }

    /**
     * Fills the object card from an object, or shows the empty state when {@code object} is null.
     *
     * @param object the selected object, or {@code null}
     */
    public void showObject(RoomObject object) {
        boolean has = object != null;
        noSelection.setVisible(!has);
        noSelection.setManaged(!has);
        for (Node n : new Node[] {objectType, objectForm, objectActions}) {
            n.setVisible(has);
            n.setManaged(has);
        }
        if (!has) {
            return;
        }
        objectType.setText(object.getTypeName());
        nameField.setText(object.getName());
        widthSpinner.getValueFactory().setValue(object.getWidth());
        heightSpinner.getValueFactory().setValue(object.getHeight());
        boolean priced = object instanceof Furniture;
        priceSpinner.setDisable(!priced);
        priceSpinner.getValueFactory().setValue(priced ? ((Furniture) object).getPrice() : 0.0);
        rotationLabel.setText(object.getRotation() + "°  (front faces " + object.getFacing().name().toLowerCase() + ")");
        rotateButton.setDisable(object instanceof RoomStructure);
    }

    private static VBox card(String title, Node... children) {
        Label heading = new Label(title);
        heading.getStyleClass().add("card-title");
        VBox card = new VBox(10, heading);
        card.getChildren().addAll(children);
        card.getStyleClass().add("card");
        return card;
    }

    private static void configureForm(GridPane grid) {
        grid.setHgap(10);
        grid.setVgap(8);
        ColumnConstraints labels = new ColumnConstraints(90);
        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);
        fields.setFillWidth(true);
        grid.getColumnConstraints().addAll(labels, fields);
    }

    private static void addRow(GridPane grid, int row, String label, Node field) {
        Label l = new Label(label);
        l.getStyleClass().add("form-label");
        GridPane.setHalignment(l, javafx.geometry.HPos.LEFT);
        grid.add(l, 0, row);
        grid.add(field, 1, row);
        if (field instanceof Label value) {
            value.getStyleClass().add("form-value");
        }
        GridPane.setFillWidth(field, true);
        l.setAlignment(Pos.CENTER_LEFT);
    }

    /**
     * Returns the object name field.
     *
     * @return the text field
     */
    public TextField getNameField() {
        return nameField;
    }

    /**
     * Returns the object width spinner.
     *
     * @return the spinner
     */
    public Spinner<Double> getWidthSpinner() {
        return widthSpinner;
    }

    /**
     * Returns the object depth spinner.
     *
     * @return the spinner
     */
    public Spinner<Double> getHeightSpinner() {
        return heightSpinner;
    }

    /**
     * Returns the object price spinner.
     *
     * @return the spinner
     */
    public Spinner<Double> getPriceSpinner() {
        return priceSpinner;
    }

    /**
     * Returns the Rotate 90° button.
     *
     * @return the button
     */
    public Button getRotateButton() {
        return rotateButton;
    }

    /**
     * Returns the Delete Object button.
     *
     * @return the button
     */
    public Button getDeleteButton() {
        return deleteButton;
    }

    /**
     * Returns the room-size label.
     *
     * @return the label
     */
    public Label getRoomSizeLabel() {
        return roomSize;
    }

    /**
     * Returns the room budget spinner.
     *
     * @return the spinner
     */
    public Spinner<Double> getBudgetSpinner() {
        return budgetSpinner;
    }

    /**
     * Returns the total-cost label.
     *
     * @return the label
     */
    public Label getTotalCostLabel() {
        return totalCost;
    }

    /**
     * Returns the Analyze Room button.
     *
     * @return the button
     */
    public Button getAnalyzeButton() {
        return analyzeButton;
    }

    /**
     * Returns the score indicator.
     *
     * @return the indicator
     */
    public ScoreIndicator getScoreIndicator() {
        return scoreIndicator;
    }

    /**
     * Returns the violation list.
     *
     * @return the list view
     */
    public ListView<RuleViolation> getViolationList() {
        return violationList;
    }
}
