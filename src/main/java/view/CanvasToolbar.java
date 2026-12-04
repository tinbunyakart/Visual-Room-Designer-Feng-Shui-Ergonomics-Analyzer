package view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.geometry.Orientation;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.util.StringConverter;

/**
 * Toolbar above the canvas: snap-to-grid and grid size, Feng Shui mode, and the zoom slider.
 */
public class CanvasToolbar extends HBox {

    private final CheckBox snapToGrid = new CheckBox("Snap to grid");
    private final ChoiceBox<Integer> gridSize = new ChoiceBox<>();
    private final CheckBox fengShuiMode = new CheckBox("Feng Shui mode");
    private final Slider zoomSlider = new Slider(RoomCanvasView.MIN_ZOOM, RoomCanvasView.MAX_ZOOM, 1.0);
    private final Label zoomLabel = new Label("100%");
    private final Button fitButton = new Button("Fit");

    /**
     * Builds the toolbar.
     */
    public CanvasToolbar() {
        getStyleClass().add("canvas-toolbar");
        setSpacing(12);
        setAlignment(Pos.CENTER_LEFT);

        snapToGrid.setSelected(true);
        gridSize.getItems().addAll(5, 10, 20, 25, 50);
        gridSize.setValue(10);
        gridSize.setConverter(new StringConverter<>() {
            @Override
            public String toString(Integer value) {
                return value == null ? "" : value + " cm";
            }

            @Override
            public Integer fromString(String text) {
                return Integer.valueOf(text.replace(" cm", "").trim());
            }
        });
        gridSize.setTooltip(new Tooltip("Grid spacing"));
        fengShuiMode.setSelected(true);
        fengShuiMode.setTooltip(new Tooltip("Include Feng Shui rules in the room analysis"));
        zoomSlider.setPrefWidth(160);
        zoomLabel.setMinWidth(44);
        zoomLabel.getStyleClass().add("muted");
        fitButton.getStyleClass().add("secondary");
        fitButton.setTooltip(new Tooltip("Fit the room to the window"));

        Label gridLabel = new Label("Grid");
        gridLabel.getStyleClass().add("muted");
        Label zoomCaption = new Label("Zoom");
        zoomCaption.getStyleClass().add("muted");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        getChildren().addAll(snapToGrid, gridLabel, gridSize, new Separator(Orientation.VERTICAL), fengShuiMode,
                spacer, zoomCaption, zoomSlider, zoomLabel, fitButton);
    }

    /**
     * Tells whether snap-to-grid is on.
     *
     * @return {@code true} if positions should snap
     */
    public boolean isSnapEnabled() {
        return snapToGrid.isSelected();
    }

    /**
     * Returns the selected grid spacing.
     *
     * @return spacing in cm
     */
    public double getGridSize() {
        return gridSize.getValue();
    }

    /**
     * Returns the snap-to-grid check box.
     *
     * @return the check box
     */
    public CheckBox getSnapToGrid() {
        return snapToGrid;
    }

    /**
     * Returns the grid-size choice box.
     *
     * @return the choice box
     */
    public ChoiceBox<Integer> getGridSizeChoice() {
        return gridSize;
    }

    /**
     * Returns the Feng Shui mode check box.
     *
     * @return the check box
     */
    public CheckBox getFengShuiMode() {
        return fengShuiMode;
    }

    /**
     * Returns the zoom slider.
     *
     * @return the slider
     */
    public Slider getZoomSlider() {
        return zoomSlider;
    }

    /**
     * Returns the zoom percentage label.
     *
     * @return the label
     */
    public Label getZoomLabel() {
        return zoomLabel;
    }

    /**
     * Returns the Fit button.
     *
     * @return the button
     */
    public Button getFitButton() {
        return fitButton;
    }
}
