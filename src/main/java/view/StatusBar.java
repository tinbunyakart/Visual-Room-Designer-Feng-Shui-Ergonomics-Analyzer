package view;

import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * Bottom status bar: a feedback message on the left, then live mouse coordinates, usable floor
 * area and the budget summary.
 */
public class StatusBar extends HBox {

    /** Kind of status message, which sets its color. */
    public enum Kind {
        /** Neutral information. */
        INFO,
        /** A completed action. */
        SUCCESS,
        /** Something could not be done. */
        ERROR
    }

    private final Label message = new Label("Ready");
    private final Label coordinates = new Label("x: -, y: -");
    private final Label area = new Label();
    private final Label budget = new Label();

    /**
     * Builds the status bar.
     */
    public StatusBar() {
        getStyleClass().add("status-bar");
        setSpacing(12);
        setAlignment(Pos.CENTER_LEFT);
        message.getStyleClass().add("status-message");
        message.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(message, Priority.ALWAYS);
        coordinates.setMinWidth(150);
        coordinates.getStyleClass().add("status-item");
        area.getStyleClass().add("status-item");
        budget.getStyleClass().add("status-item");
        getChildren().addAll(message, new Separator(Orientation.VERTICAL), coordinates,
                new Separator(Orientation.VERTICAL), area, new Separator(Orientation.VERTICAL), budget);
    }

    /**
     * Shows a message.
     *
     * @param text the message
     * @param kind its kind
     */
    public void setMessage(String text, Kind kind) {
        message.setText(text);
        message.getStyleClass().removeAll("info", "success", "error");
        message.getStyleClass().add(kind.name().toLowerCase());
    }

    /**
     * Shows the pointer position in room coordinates.
     *
     * @param x x in cm
     * @param y y in cm
     */
    public void setCoordinates(double x, double y) {
        coordinates.setText(String.format("x: %.0f cm, y: %.0f cm", x, y));
    }

    /**
     * Shows that the pointer is outside the canvas.
     */
    public void clearCoordinates() {
        coordinates.setText("x: -, y: -");
    }

    /**
     * Shows the usable floor area.
     *
     * @param usableM2 usable area in m²
     * @param ratio    usable fraction of the floor, 0..1
     */
    public void setUsableArea(double usableM2, double ratio) {
        area.setText(String.format("Usable area: %.2f m² (%.0f%%)", usableM2, ratio * 100));
    }

    /**
     * Shows the budget summary and turns red when over budget.
     *
     * @param totalCost total furniture cost
     * @param budgetValue the budget (0 = not set)
     */
    public void setBudget(double totalCost, double budgetValue) {
        budget.getStyleClass().remove("over-budget");
        if (budgetValue <= 0) {
            budget.setText(String.format("Total: %,.0f THB (no budget set)", totalCost));
            return;
        }
        budget.setText(String.format("Total: %,.0f / %,.0f THB (%.0f%%)", totalCost, budgetValue,
                totalCost / budgetValue * 100));
        if (totalCost > budgetValue) {
            budget.getStyleClass().add("over-budget");
        }
    }
}
