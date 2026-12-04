package view;

import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.stage.Window;

/**
 * Creates consistently styled alerts and dialogs owned by the main window.
 */
public class Dialogs {

    private final Window owner;
    private final String stylesheet;

    /**
     * Creates the helper.
     *
     * @param owner      owner window for all dialogs
     * @param stylesheet external form of the application stylesheet URL, or {@code null}
     */
    public Dialogs(Window owner, String stylesheet) {
        this.owner = owner;
        this.stylesheet = stylesheet;
    }

    /**
     * Applies the owner window and the application stylesheet to a dialog.
     *
     * @param dialog the dialog
     * @param <T>    the dialog result type
     * @return the same dialog
     */
    public <T> Dialog<T> style(Dialog<T> dialog) {
        if (dialog.getOwner() == null && owner != null) {
            dialog.initOwner(owner);
        }
        if (stylesheet != null && !dialog.getDialogPane().getStylesheets().contains(stylesheet)) {
            dialog.getDialogPane().getStylesheets().add(stylesheet);
        }
        dialog.getDialogPane().getStyleClass().add("app-dialog");
        return dialog;
    }

    /**
     * Shows an information message.
     *
     * @param title   window title
     * @param header  bold header
     * @param content body text
     */
    public void info(String title, String header, String content) {
        show(Alert.AlertType.INFORMATION, title, header, content);
    }

    /**
     * Shows an error message.
     *
     * @param title   window title
     * @param header  bold header
     * @param content body text
     */
    public void error(String title, String header, String content) {
        show(Alert.AlertType.ERROR, title, header, content);
    }

    /**
     * Asks the user to confirm an action.
     *
     * @param title   window title
     * @param header  bold header (the question)
     * @param content body text
     * @return {@code true} if the user pressed OK
     */
    public boolean confirm(String title, String header, String content) {
        Alert alert = alert(Alert.AlertType.CONFIRMATION, title, header, content);
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.OK;
    }

    /**
     * Shows the controls and keyboard shortcuts.
     */
    public void showControls() {
        info("Controls & Shortcuts", "How to use Visual Room Designer", String.join("\n",
                "Add:  click a palette tile, or drag it onto the room.",
                "Select:  click an object. Esc clears the selection.",
                "Move:  drag (snaps to the grid when enabled). Arrow keys nudge by one grid step,",
                "          Shift+Arrow by 1 cm. Doors and windows slide along / jump between walls.",
                "Rotate:  R or the Rotate 90° button.",
                "Delete:  Delete / Backspace.",
                "Undo / Redo:  Ctrl/Cmd+Z  /  Ctrl/Cmd+Shift+Z.",
                "Zoom:  slider, Fit button, Ctrl/Cmd + mouse wheel, Ctrl/Cmd+0 to fit.",
                "",
                "Red outline = overlapping or outside the room.",
                "Orange dashed outline = object involved in the selected analysis issue."));
    }

    /**
     * Shows the About box.
     */
    public void showAbout() {
        info("About", "Visual Room Designer + Feng Shui & Ergonomics Analyzer",
                "Design a 2D room layout, then analyze it against ergonomic standards (walkways, door "
                        + "clearance, desk lighting, budget) and optional Feng Shui guidelines.\n\n"
                        + "Programming Methodology final project, built with Java 25 and JavaFX.");
    }

    private void show(Alert.AlertType type, String title, String header, String content) {
        alert(type, title, header, content).showAndWait();
    }

    private Alert alert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        style(alert);
        return alert;
    }
}
