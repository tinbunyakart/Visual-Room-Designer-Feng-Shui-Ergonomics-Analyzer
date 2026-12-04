package view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.RuleViolation;

/**
 * List cell showing one violation: a colored severity badge, the rule name, the problem and the
 * recommended fix.
 */
public class ViolationCell extends ListCell<RuleViolation> {

    private final Label badge = new Label();
    private final Label rule = new Label();
    private final Label message = new Label();
    private final Label recommendation = new Label();
    private final VBox content;

    /**
     * Creates the cell.
     */
    public ViolationCell() {
        badge.getStyleClass().add("badge");
        rule.getStyleClass().add("violation-rule");
        message.getStyleClass().add("violation-message");
        recommendation.getStyleClass().add("violation-recommendation");
        message.setWrapText(true);
        recommendation.setWrapText(true);
        HBox header = new HBox(8, badge, rule);
        header.setAlignment(Pos.CENTER_LEFT);
        content = new VBox(4, header, message, recommendation);
        content.getStyleClass().add("violation-content");
        getStyleClass().add("violation-cell");
        listViewProperty().addListener((obs, old, list) -> {
            if (list != null) {
                content.maxWidthProperty().bind(list.widthProperty().subtract(34));
                content.prefWidthProperty().bind(list.widthProperty().subtract(34));
            }
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void updateItem(RuleViolation item, boolean empty) {
        super.updateItem(item, empty);
        setText(null);
        if (empty || item == null) {
            setGraphic(null);
            return;
        }
        badge.setText(item.getSeverity().name());
        badge.getStyleClass().removeAll("badge-error", "badge-warning", "badge-info");
        badge.getStyleClass().add("badge-" + item.getSeverity().name().toLowerCase());
        rule.setText(item.getRuleName());
        message.setText(item.getMessage());
        recommendation.setText("Fix: " + item.getRecommendation());
        setGraphic(content);
    }
}
