package controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import com.google.gson.JsonParseException;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.WritableImage;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Room;
import util.RoomSerializer;
import view.Dialogs;
import view.RoomCanvasView;
import view.StatusBar;

/**
 * File operations: open and save room plans as JSON, export the plan as PNG, and ask before
 * discarding unsaved changes.
 */
public class FileController {

    private static final FileChooser.ExtensionFilter JSON =
            new FileChooser.ExtensionFilter("Room plan (*.json)", "*.json");
    private static final FileChooser.ExtensionFilter PNG =
            new FileChooser.ExtensionFilter("PNG image (*.png)", "*.png");

    private final Stage stage;
    private final EditorSession session;
    private final RoomCanvasView canvasView;
    private final Dialogs dialogs;
    private final StatusBar statusBar;
    private File lastDirectory;

    /**
     * Creates the controller.
     *
     * @param stage      the main window (owner of file choosers)
     * @param session    the editor session
     * @param canvasView the canvas, used for PNG export
     * @param dialogs    dialog helper
     * @param statusBar  status bar for feedback
     */
    public FileController(Stage stage, EditorSession session, RoomCanvasView canvasView, Dialogs dialogs,
                          StatusBar statusBar) {
        this.stage = stage;
        this.session = session;
        this.canvasView = canvasView;
        this.dialogs = dialogs;
        this.statusBar = statusBar;
    }

    /**
     * Asks the user whether unsaved changes may be discarded.
     *
     * @return {@code true} if there are no unsaved changes or the user agreed to discard them
     */
    public boolean confirmDiscardChanges() {
        return !session.isDirty() || dialogs.confirm("Unsaved changes", "Discard unsaved changes?",
                "The current room has changes that have not been saved.");
    }

    /**
     * Lets the user pick a JSON file and loads it, replacing the current room.
     */
    public void open() {
        if (!confirmDiscardChanges()) {
            return;
        }
        FileChooser chooser = chooser("Open Room Plan", JSON);
        File file = chooser.showOpenDialog(stage);
        if (file == null) {
            return;
        }
        rememberDirectory(file);
        try {
            Room room = RoomSerializer.load(file.toPath());
            session.replaceRoom(room, file.toPath());
            statusBar.setMessage("Opened " + file.getName() + ".", StatusBar.Kind.SUCCESS);
        } catch (IOException | JsonParseException e) {
            dialogs.error("Open failed", "Could not open " + file.getName(), e.getMessage());
            statusBar.setMessage("Open failed: " + e.getMessage(), StatusBar.Kind.ERROR);
        }
    }

    /**
     * Saves to the current file, or asks for one if the room was never saved.
     *
     * @return {@code true} if the room was saved
     */
    public boolean save() {
        Path current = session.getCurrentFile();
        return current == null ? saveAs() : write(current);
    }

    /**
     * Asks for a file name and saves the room there.
     *
     * @return {@code true} if the room was saved
     */
    public boolean saveAs() {
        FileChooser chooser = chooser("Save Room Plan", JSON);
        chooser.setInitialFileName(session.getCurrentFile() == null ? "room-plan.json"
                : session.getCurrentFile().getFileName().toString());
        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            return false;
        }
        rememberDirectory(file);
        if (!file.getName().toLowerCase().endsWith(".json")) {
            file = new File(file.getParentFile(), file.getName() + ".json");
        }
        return write(file.toPath());
    }

    /**
     * Exports a clean image of the floor plan as PNG.
     */
    public void exportPng() {
        FileChooser chooser = chooser("Export Plan as PNG", PNG);
        chooser.setInitialFileName("room-plan.png");
        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }
        rememberDirectory(file);
        if (!file.getName().toLowerCase().endsWith(".png")) {
            file = new File(file.getParentFile(), file.getName() + ".png");
        }
        try {
            WritableImage image = canvasView.snapshotForExport();
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", file);
            statusBar.setMessage("Exported " + file.getName() + ".", StatusBar.Kind.SUCCESS);
        } catch (IOException e) {
            dialogs.error("Export failed", "Could not write " + file.getName(), e.getMessage());
        }
    }

    private boolean write(Path file) {
        try {
            RoomSerializer.save(session.getRoom(), file);
            session.markSaved(file);
            statusBar.setMessage("Saved " + file.getFileName() + ".", StatusBar.Kind.SUCCESS);
            return true;
        } catch (IOException e) {
            dialogs.error("Save failed", "Could not save " + file.getFileName(), e.getMessage());
            return false;
        }
    }

    private FileChooser chooser(String title, FileChooser.ExtensionFilter filter) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(filter);
        if (lastDirectory != null && lastDirectory.isDirectory()) {
            chooser.setInitialDirectory(lastDirectory);
        }
        return chooser;
    }

    private void rememberDirectory(File file) {
        lastDirectory = file.getParentFile();
    }
}
