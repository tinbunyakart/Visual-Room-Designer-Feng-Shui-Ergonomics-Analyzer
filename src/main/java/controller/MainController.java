package controller;

import java.util.HashSet;
import java.util.Set;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.stage.Stage;
import logic.ClearRoomCommand;
import logic.CollisionDetector;
import logic.DeleteObjectCommand;
import logic.PlaceObjectCommand;
import logic.PlacementHelper;
import logic.RoomMetrics;
import logic.RotateObjectCommand;
import model.AnalysisResult;
import model.ObjectType;
import model.Rect;
import model.Room;
import model.RoomObject;
import model.RoomStructure;
import model.Severity;
import view.AppMenuBar;
import view.CanvasToolbar;
import view.Dialogs;
import view.MainView;
import view.NewRoomDialog;
import view.RoomCanvasView;
import view.StatusBar;

/**
 * Top-level controller. Wires the menu bar, toolbar, palette and window to the
 * {@link EditorSession}, owns the shared editing actions (place, rotate, delete, clear, undo,
 * redo, analyze), and keeps every view in sync whenever the session changes. Canvas input,
 * inspector edits and file I/O are delegated to {@link CanvasController},
 * {@link InspectorController} and {@link FileController}.
 */
public class MainController {

    private static final String APP_NAME = "Visual Room Designer";

    private final Stage stage;
    private final MainView view;
    private final EditorSession session;
    private final Dialogs dialogs;
    private final RoomCanvasView canvasView;
    private final StatusBar statusBar;
    private final CanvasToolbar toolbar;
    private final FileController files;
    private final InspectorController inspector;
    private final CanvasController canvas;

    /**
     * Creates the controller and its sub-controllers.
     *
     * @param stage   the main window
     * @param view    the root view
     * @param session the editor session
     * @param dialogs dialog helper
     */
    public MainController(Stage stage, MainView view, EditorSession session, Dialogs dialogs) {
        this.stage = stage;
        this.view = view;
        this.session = session;
        this.dialogs = dialogs;
        this.canvasView = view.getCanvasView();
        this.statusBar = view.getStatusBar();
        this.toolbar = view.getToolbar();
        this.files = new FileController(stage, session, canvasView, dialogs, statusBar);
        this.inspector = new InspectorController(view.getInspector(), session, statusBar, this);
        this.canvas = new CanvasController(canvasView, toolbar, statusBar, session, this);
    }

    /**
     * Installs all handlers and listeners and shows the initial state.
     */
    public void start() {
        canvas.install();
        inspector.install();
        installMenus();
        installToolbar();
        view.getPalette().setOnTypeChosen(type -> {
            placeNewObject(type, session.getRoom().getWidth() / 2, session.getRoom().getHeight() / 2);
            // Clicking a tile leaves focus on the palette, so give it back to the canvas for R / Delete.
            canvasView.getCanvas().requestFocus();
        });

        session.revisionProperty().addListener((obs, old, value) -> refresh());
        session.roomProperty().addListener((obs, old, room) -> {
            canvasView.setRoom(room);
            fitZoomLater();
        });
        session.selectedIdProperty().addListener((obs, old, id) -> {
            canvasView.setSelectedId(id);
            inspector.refreshSelection();
            updateMenuState();
        });
        session.highlightedIdsProperty().addListener((obs, old, ids) -> canvasView.setHighlightedIds(ids));
        session.analysisProperty().addListener((obs, old, result) -> inspector.showAnalysis(result));
        session.dirtyProperty().addListener((obs, old, dirty) -> updateTitle());

        stage.setOnCloseRequest(e -> {
            if (!files.confirmDiscardChanges()) {
                e.consume();
            }
        });

        canvasView.setRoom(session.getRoom());
        inspector.showAnalysis(session.getAnalysis());
        refresh();
        statusBar.setMessage("Ready. Add furniture from the palette on the left.", StatusBar.Kind.INFO);
    }

    /**
     * Fits the room to the visible canvas area once layout has happened.
     */
    public void fitZoomLater() {
        Platform.runLater(this::fitZoom);
    }

    private void fitZoom() {
        Bounds viewport = view.getCanvasScroll().getViewportBounds();
        toolbar.getZoomSlider().setValue(canvasView.computeFitZoom(viewport.getWidth(), viewport.getHeight()));
    }

    private void installMenus() {
        AppMenuBar menu = view.getAppMenuBar();
        menu.getNewRoom().setOnAction(e -> newRoom());
        menu.getOpen().setOnAction(e -> files.open());
        menu.getSave().setOnAction(e -> {
            inspector.commitPendingEdits();
            files.save();
        });
        menu.getSaveAs().setOnAction(e -> {
            inspector.commitPendingEdits();
            files.saveAs();
        });
        menu.getExportPng().setOnAction(e -> files.exportPng());
        menu.getExit().setOnAction(e -> exit());
        menu.getUndo().setOnAction(e -> undo());
        menu.getRedo().setOnAction(e -> redo());
        menu.getRotateItem().setOnAction(e -> rotateSelected());
        menu.getDelete().setOnAction(e -> deleteSelected());
        menu.getClearRoom().setOnAction(e -> clearRoom());
        menu.getShowGrid().selectedProperty().addListener((obs, old, on) -> canvasView.setShowGrid(on));
        menu.getFengShuiOverlay().selectedProperty().addListener((obs, old, on) -> {
            canvasView.setFengShuiOverlay(on);
            statusBar.setMessage(on ? "Feng Shui overlay on: purple bands are door energy paths, arrows show "
                    + "where each bed's foot points." : "Feng Shui overlay off.", StatusBar.Kind.INFO);
        });
        menu.getResetZoom().setOnAction(e -> fitZoom());
        menu.getControls().setOnAction(e -> dialogs.showControls());
        menu.getAbout().setOnAction(e -> dialogs.showAbout());
    }

    private void installToolbar() {
        toolbar.getZoomSlider().valueProperty().addListener((obs, old, value) -> {
            canvasView.setZoom(value.doubleValue());
            toolbar.getZoomLabel().setText(String.format("%.0f%%", canvasView.getZoom() * 100));
        });
        toolbar.getFitButton().setOnAction(e -> fitZoom());
        toolbar.getGridSizeChoice().valueProperty().addListener((obs, old, value) -> {
            canvasView.setGridSize(value);
            statusBar.setMessage("Grid size set to " + value + " cm.", StatusBar.Kind.INFO);
        });
        toolbar.getFengShuiMode().setSelected(session.isFengShuiEnabled());
        toolbar.getFengShuiMode().selectedProperty().addListener((obs, old, on) -> {
            session.setFengShuiEnabled(on);
            statusBar.setMessage("Feng Shui rules " + (on ? "included in" : "excluded from") + " the analysis.",
                    StatusBar.Kind.INFO);
        });
        toolbar.getSnapToGrid().selectedProperty().addListener((obs, old, on) ->
                statusBar.setMessage("Snap to grid " + (on ? "on" : "off") + ".", StatusBar.Kind.INFO));
        canvasView.setGridSize(toolbar.getGridSize());
    }

    /**
     * Adds a new object of the given type centered on a room point. Furniture is snapped to the
     * grid and kept inside the walls; doors and windows attach to the nearest wall.
     *
     * @param type    the type to add
     * @param centerX room x of the drop point (cm)
     * @param centerY room y of the drop point (cm)
     */
    public void placeNewObject(ObjectType type, double centerX, double centerY) {
        Room room = session.getRoom();
        RoomObject object;
        if (type.isStructure()) {
            PlacementHelper.WallPlacement p = PlacementHelper.snapToWall(room, type.getDefaultWidth(),
                    type.getDefaultHeight(), centerX, centerY);
            object = type.create(p.x(), p.y(), p.rotation());
        } else {
            Rect r = PlacementHelper.centeredAt(type.getDefaultWidth(), type.getDefaultHeight(), centerX, centerY);
            if (toolbar.isSnapEnabled()) {
                r = PlacementHelper.snapToGrid(r, toolbar.getGridSize());
            }
            r = PlacementHelper.clampInside(room, r);
            object = type.create(r.x(), r.y(), 0);
        }
        if (session.execute(new PlaceObjectCommand(room, object))) {
            session.select(object.getId());
            boolean overlaps = !CollisionDetector.findCollisions(room, object, object.getBounds()).isEmpty();
            statusBar.setMessage(overlaps
                    ? "Added " + type.getDisplayName() + ". It overlaps something: drag it to a free spot."
                    : "Added " + type.getDisplayName() + ".", overlaps ? StatusBar.Kind.ERROR : StatusBar.Kind.SUCCESS);
        } else {
            statusBar.setMessage("There is not enough space in this room for a " + type.getDisplayName() + ".",
                    StatusBar.Kind.ERROR);
        }
    }

    /**
     * Rotates the selected furniture 90° clockwise. Doors and windows follow their wall instead.
     */
    public void rotateSelected() {
        RoomObject o = session.getSelectedObject().orElse(null);
        if (o == null) {
            statusBar.setMessage("Select an object to rotate.", StatusBar.Kind.INFO);
            return;
        }
        if (o instanceof RoomStructure) {
            statusBar.setMessage("Doors and windows follow the wall. Drag them along or onto another wall.",
                    StatusBar.Kind.INFO);
            return;
        }
        int target = (o.getRotation() + 90) % 360;
        if (session.execute(new RotateObjectCommand(session.getRoom(), o.getId(), target))) {
            statusBar.setMessage("Rotated " + o.getName() + " to " + target + "°.", StatusBar.Kind.SUCCESS);
        } else {
            statusBar.setMessage("Not enough space to rotate " + o.getName() + " here. Move it away from the wall first.",
                    StatusBar.Kind.ERROR);
        }
    }

    /**
     * Deletes the selected object.
     */
    public void deleteSelected() {
        RoomObject o = session.getSelectedObject().orElse(null);
        if (o == null) {
            statusBar.setMessage("Select an object to delete.", StatusBar.Kind.INFO);
            return;
        }
        if (session.execute(new DeleteObjectCommand(session.getRoom(), o.getId()))) {
            session.select(null);
            statusBar.setMessage("Deleted " + o.getName() + ". Press Ctrl/Cmd+Z to undo.", StatusBar.Kind.SUCCESS);
        }
    }

    /**
     * Re-runs the analysis and reports the outcome.
     */
    public void analyzeNow() {
        AnalysisResult result = session.analyze();
        statusBar.setMessage(String.format("Analysis complete: score %d/100, %d errors, %d warnings.",
                        result.getScore(), result.countBySeverity(Severity.ERROR),
                        result.countBySeverity(Severity.WARNING)),
                result.hasErrors() ? StatusBar.Kind.ERROR : StatusBar.Kind.SUCCESS);
    }

    private void undo() {
        String description = session.getHistory().getUndoDescription().orElse("");
        if (session.undo()) {
            statusBar.setMessage("Undid: " + description, StatusBar.Kind.INFO);
        }
    }

    private void redo() {
        String description = session.getHistory().getRedoDescription().orElse("");
        if (session.redo()) {
            statusBar.setMessage("Redid: " + description, StatusBar.Kind.INFO);
        }
    }

    private void clearRoom() {
        if (session.getRoom().getObjectCount() == 0) {
            statusBar.setMessage("The room is already empty.", StatusBar.Kind.INFO);
            return;
        }
        if (dialogs.confirm("Clear Room", "Remove every object from the room?", "You can undo this with Ctrl/Cmd+Z.")
                && session.execute(new ClearRoomCommand(session.getRoom()))) {
            session.select(null);
            statusBar.setMessage("Room cleared.", StatusBar.Kind.SUCCESS);
        }
    }

    private void newRoom() {
        if (!files.confirmDiscardChanges()) {
            return;
        }
        Room current = session.getRoom();
        NewRoomDialog dialog = new NewRoomDialog(current.getWidth(), current.getHeight(), current.getBudget());
        dialogs.style(dialog);
        dialog.showAndWait().ifPresent(room -> {
            session.replaceRoom(room, null);
            statusBar.setMessage(String.format("Created a new %.0f x %.0f cm room.", room.getWidth(), room.getHeight()),
                    StatusBar.Kind.SUCCESS);
        });
    }

    private void exit() {
        if (files.confirmDiscardChanges()) {
            Platform.exit();
        }
    }

    private void refresh() {
        Room room = session.getRoom();
        canvasView.setProblemIds(problemIds(room));
        canvasView.setSelectedId(session.getSelectedId());
        inspector.refreshSelection();
        statusBar.setUsableArea(RoomMetrics.usableArea(room) / RoomMetrics.CM2_PER_M2, RoomMetrics.usableRatio(room));
        statusBar.setBudget(room.getTotalCost(), room.getBudget());
        updateMenuState();
        updateTitle();
    }

    private static Set<String> problemIds(Room room) {
        Set<String> ids = new HashSet<>();
        for (CollisionDetector.Collision c : CollisionDetector.findAllCollisions(room)) {
            ids.add(c.first().getId());
            ids.add(c.second().getId());
        }
        CollisionDetector.findOutOfBounds(room).forEach(o -> ids.add(o.getId()));
        return ids;
    }

    private void updateMenuState() {
        AppMenuBar menu = view.getAppMenuBar();
        menu.getUndo().setDisable(!session.getHistory().canUndo());
        menu.getUndo().setText(session.getHistory().getUndoDescription().map(d -> "Undo " + d).orElse("Undo"));
        menu.getRedo().setDisable(!session.getHistory().canRedo());
        menu.getRedo().setText(session.getHistory().getRedoDescription().map(d -> "Redo " + d).orElse("Redo"));
        boolean hasSelection = session.getSelectedObject().isPresent();
        menu.getRotateItem().setDisable(!hasSelection);
        menu.getDelete().setDisable(!hasSelection);
    }

    private void updateTitle() {
        String file = session.getCurrentFile() == null ? "Untitled" : session.getCurrentFile().getFileName().toString();
        stage.setTitle(APP_NAME + " - " + file + (session.isDirty() ? " *" : ""));
    }
}
