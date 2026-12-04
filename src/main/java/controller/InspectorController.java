package controller;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import javafx.scene.control.Spinner;
import logic.RenameObjectCommand;
import logic.ResizeObjectCommand;
import logic.SetPriceCommand;
import model.AnalysisResult;
import model.Room;
import model.RoomObject;
import model.RuleViolation;
import view.Controls;
import view.InspectorPanel;
import view.StatusBar;

/**
 * Connects the inspector panel to the session: shows the selected object and room settings,
 * turns edits into undoable commands, and shows the analysis. Picking an issue highlights its
 * objects on the canvas.
 */
public class InspectorController {

    private final InspectorPanel panel;
    private final EditorSession session;
    private final StatusBar statusBar;
    private final MainController main;
    private boolean updating;

    /**
     * Creates the controller.
     *
     * @param panel     the inspector panel
     * @param session   the editor session
     * @param statusBar the status bar
     * @param main      main controller providing shared actions
     */
    public InspectorController(InspectorPanel panel, EditorSession session, StatusBar statusBar,
                               MainController main) {
        this.panel = panel;
        this.session = session;
        this.statusBar = statusBar;
        this.main = main;
    }

    /**
     * Attaches the handlers.
     */
    public void install() {
        panel.getNameField().setOnAction(e -> commitName());
        panel.getNameField().focusedProperty().addListener((obs, was, focused) -> {
            if (!focused) {
                commitName();
            }
        });
        panel.getWidthSpinner().valueProperty().addListener((obs, old, value) -> commitSize());
        panel.getHeightSpinner().valueProperty().addListener((obs, old, value) -> commitSize());
        panel.getPriceSpinner().valueProperty().addListener((obs, old, value) -> commitPrice());
        panel.getBudgetSpinner().valueProperty().addListener((obs, old, value) -> commitBudget(value));
        panel.getRotateButton().setOnAction(e -> main.rotateSelected());
        panel.getDeleteButton().setOnAction(e -> main.deleteSelected());
        panel.getAnalyzeButton().setOnAction(e -> main.analyzeNow());
        panel.getViolationList().getSelectionModel().selectedItemProperty()
                .addListener((obs, old, violation) -> onViolationSelected(violation));
    }

    /**
     * Refreshes the selected-object card and room card from the session.
     */
    public void refreshSelection() {
        updating = true;
        try {
            panel.showObject(session.getSelectedObject().orElse(null));
            Room room = session.getRoom();
            panel.getRoomSizeLabel().setText(String.format("%.0f x %.0f cm (%.2f m²)", room.getWidth(),
                    room.getHeight(), room.getWidth() * room.getHeight() / 10_000));
            if (!panel.getBudgetSpinner().isFocused()) {
                panel.getBudgetSpinner().getValueFactory().setValue(room.getBudget());
            }
            panel.getTotalCostLabel().setText(String.format("%,.0f THB", room.getTotalCost()));
        } finally {
            updating = false;
        }
    }

    /**
     * Shows the latest analysis result: score bar and issue list.
     *
     * @param result the result
     */
    public void showAnalysis(AnalysisResult result) {
        panel.getScoreIndicator().setResult(result);
        panel.getViolationList().getItems().setAll(result.getViolations());
    }

    private void onViolationSelected(RuleViolation violation) {
        if (violation == null) {
            session.setHighlightedIds(Set.of());
            return;
        }
        session.setHighlightedIds(new HashSet<>(violation.getObjectIds()));
        statusBar.setMessage(violation.getRecommendation(), StatusBar.Kind.INFO);
    }

    private void commitName() {
        Optional<RoomObject> selected = session.getSelectedObject();
        if (updating || selected.isEmpty()) {
            return;
        }
        String text = panel.getNameField().getText();
        if (text == null || text.isBlank()) {
            panel.getNameField().setText(selected.get().getName());
            statusBar.setMessage("Name cannot be empty.", StatusBar.Kind.ERROR);
            return;
        }
        session.execute(new RenameObjectCommand(session.getRoom(), selected.get().getId(), text));
    }

    private void commitSize() {
        Optional<RoomObject> selected = session.getSelectedObject();
        if (updating || selected.isEmpty()) {
            return;
        }
        RoomObject o = selected.get();
        double w = panel.getWidthSpinner().getValue();
        double h = panel.getHeightSpinner().getValue();
        if (w == o.getWidth() && h == o.getHeight()) {
            return;
        }
        if (session.execute(new ResizeObjectCommand(session.getRoom(), o.getId(), w, h))) {
            statusBar.setMessage(String.format("Resized %s to %.0f x %.0f cm.", o.getName(), w, h),
                    StatusBar.Kind.SUCCESS);
        } else {
            statusBar.setMessage("Cannot resize " + o.getName() + ": it would extend outside the room.",
                    StatusBar.Kind.ERROR);
            refreshSelection();
        }
    }

    private void commitPrice() {
        Optional<RoomObject> selected = session.getSelectedObject();
        if (updating || selected.isEmpty()) {
            return;
        }
        session.execute(new SetPriceCommand(session.getRoom(), selected.get().getId(),
                panel.getPriceSpinner().getValue()));
    }

    private void commitBudget(Double value) {
        if (updating || value == null || value == session.getRoom().getBudget()) {
            return;
        }
        session.getRoom().setBudget(value);
        session.markChanged();
    }

    /**
     * Commits any half-typed spinner text (used before saving).
     */
    public void commitPendingEdits() {
        for (Spinner<Double> s : java.util.List.of(panel.getWidthSpinner(), panel.getHeightSpinner(),
                panel.getPriceSpinner(), panel.getBudgetSpinner())) {
            Controls.commitText(s);
        }
    }
}
