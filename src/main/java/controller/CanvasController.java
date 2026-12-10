package controller;

import java.util.Optional;

import javafx.scene.canvas.Canvas;
import javafx.scene.input.DragEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.input.TransferMode;
import logic.CollisionDetector;
import logic.Command;
import logic.MoveObjectCommand;
import logic.PlacementHelper;
import logic.SetPlacementCommand;
import model.Direction;
import model.ObjectType;
import model.Rect;
import model.Room;
import model.RoomObject;
import model.RoomStructure;
import util.GridSnapper;
import view.CanvasToolbar;
import view.PalettePanel;
import view.RoomCanvasView;
import view.StatusBar;

/**
 * Handles all input on the floor-plan canvas:
 * <ul>
 *   <li>click to select (or clear the selection on empty floor);</li>
 *   <li>drag to move, with a live preview that turns red when the object would overlap something
 *       or leave the room; furniture snaps to the grid, doors and windows slide along / jump between walls;</li>
 *   <li>keyboard: R rotate, Delete/Backspace delete, arrows nudge, Esc deselect;</li>
 *   <li>Ctrl/Cmd + mouse wheel zoom, and drops from the palette.</li>
 * </ul>
 * Every committed change goes through a {@link Command} so it can be undone.
 */
public class CanvasController {

    private final RoomCanvasView canvasView;
    private final CanvasToolbar toolbar;
    private final StatusBar statusBar;
    private final EditorSession session;
    private final MainController main;

    private String dragId;
    private double dragOffsetX;
    private double dragOffsetY;

    /**
     * Creates the controller.
     *
     * @param canvasView the canvas view
     * @param toolbar    toolbar providing snap and grid settings and the zoom slider
     * @param statusBar  status bar for coordinates and messages
     * @param session    the editor session
     * @param main       main controller providing shared actions (rotate, delete, place)
     */
    public CanvasController(RoomCanvasView canvasView, CanvasToolbar toolbar, StatusBar statusBar,
                            EditorSession session, MainController main) {
        this.canvasView = canvasView;
        this.toolbar = toolbar;
        this.statusBar = statusBar;
        this.session = session;
        this.main = main;
    }

    /**
     * Attaches the input handlers to the canvas.
     */
    public void install() {
        Canvas canvas = canvasView.getCanvas();
        canvas.setOnMousePressed(this::onMousePressed);
        canvas.setOnMouseDragged(this::onMouseDragged);
        canvas.setOnMouseReleased(this::onMouseReleased);
        canvas.setOnMouseMoved(this::onMouseMoved);
        canvas.setOnMouseExited(e -> statusBar.clearCoordinates());
        canvas.setOnKeyPressed(this::onKeyPressed);
        canvas.setOnDragOver(this::onDragOver);
        canvas.setOnDragDropped(this::onDragDropped);
        canvas.setOnScroll(this::onScroll);
    }

    private Room room() {
        return session.getRoom();
    }

    private void onMousePressed(MouseEvent e) {
        canvasView.getCanvas().requestFocus();
        // The enclosing ScrollPane grabs focus on every mouse press, which would stop R/Delete
        // from reaching the canvas, so the press must not bubble up to it.
        e.consume();
        if (e.getButton() != MouseButton.PRIMARY) {
            return;
        }
        double x = canvasView.toRoomX(e.getX());
        double y = canvasView.toRoomY(e.getY());
        Optional<RoomObject> hit = canvasView.objectAt(x, y);
        if (hit.isPresent()) {
            RoomObject o = hit.get();
            session.select(o.getId());
            dragId = o.getId();
            dragOffsetX = x - o.getX();
            dragOffsetY = y - o.getY();
            statusBar.setMessage("Selected " + o.getName() + ". Drag to move, R to rotate, Delete to remove.",
                    StatusBar.Kind.INFO);
        } else {
            session.select(null);
            dragId = null;
        }
    }

    private void onMouseDragged(MouseEvent e) {
        double x = canvasView.toRoomX(e.getX());
        double y = canvasView.toRoomY(e.getY());
        statusBar.setCoordinates(x, y);
        if (dragId == null) {
            return;
        }
        Optional<RoomObject> found = room().findById(dragId);
        if (found.isEmpty()) {
            return;
        }
        RoomObject o = found.get();
        Rect bounds;
        int rotation;
        if (o instanceof RoomStructure) {
            PlacementHelper.WallPlacement p = PlacementHelper.snapToWall(room(), o.getWidth(), o.getHeight(), x, y);
            rotation = p.rotation();
            bounds = footprint(o, p.x(), p.y(), rotation);
        } else {
            double nx = x - dragOffsetX;
            double ny = y - dragOffsetY;
            if (toolbar.isSnapEnabled()) {
                nx = GridSnapper.snap(nx, toolbar.getGridSize());
                ny = GridSnapper.snap(ny, toolbar.getGridSize());
            }
            rotation = o.getRotation();
            // Stop at the walls instead of letting the item leave the room (which would cancel the move).
            bounds = PlacementHelper.clampInside(room(), footprint(o, nx, ny, rotation));
        }
        boolean invalid = !room().isInside(bounds) || !CollisionDetector.findCollisions(room(), o, bounds).isEmpty();
        canvasView.setPreview(new RoomCanvasView.Preview(o.getId(), bounds, rotation, invalid));
    }

    private void onMouseReleased(MouseEvent e) {
        RoomCanvasView.Preview preview = canvasView.getPreview();
        String id = dragId;
        dragId = null;
        if (preview == null || id == null) {
            return;
        }
        canvasView.setPreview(null);
        RoomObject o = room().findById(id).orElse(null);
        if (o == null) {
            return;
        }
        Rect target = preview.bounds();
        if (target.x() == o.getX() && target.y() == o.getY() && preview.rotation() == o.getRotation()) {
            return;
        }
        if (!room().isInside(target)) {
            statusBar.setMessage(o.getName() + " cannot be placed outside the room. Move cancelled.",
                    StatusBar.Kind.ERROR);
            return;
        }
        Command command = o instanceof RoomStructure
                ? new SetPlacementCommand(room(), id, target.x(), target.y(), preview.rotation())
                : new MoveObjectCommand(room(), id, target.x(), target.y());
        if (session.execute(command)) {
            if (preview.invalid()) {
                statusBar.setMessage(o.getName() + " now overlaps another object (shown in red).",
                        StatusBar.Kind.ERROR);
            } else {
                statusBar.setMessage(String.format("Moved %s to (%.0f, %.0f) cm.", o.getName(), target.x(), target.y()),
                        StatusBar.Kind.SUCCESS);
            }
        }
    }

    private void onMouseMoved(MouseEvent e) {
        double x = canvasView.toRoomX(e.getX());
        double y = canvasView.toRoomY(e.getY());
        statusBar.setCoordinates(x, y);
        canvasView.getCanvas().setCursor(canvasView.objectAt(x, y).isPresent()
                ? javafx.scene.Cursor.HAND : javafx.scene.Cursor.DEFAULT);
    }

    private void onKeyPressed(KeyEvent e) {
        KeyCode code = e.getCode();
        if (e.isShortcutDown()) {
            return;
        }
        switch (code) {
            case R -> main.rotateSelected();
            case DELETE, BACK_SPACE -> main.deleteSelected();
            case ESCAPE -> session.select(null);
            case LEFT -> nudge(-1, 0, e.isShiftDown());
            case RIGHT -> nudge(1, 0, e.isShiftDown());
            case UP -> nudge(0, -1, e.isShiftDown());
            case DOWN -> nudge(0, 1, e.isShiftDown());
            default -> {
                return;
            }
        }
        e.consume();
    }

    private void nudge(int dx, int dy, boolean fine) {
        Optional<RoomObject> selected = session.getSelectedObject();
        if (selected.isEmpty()) {
            return;
        }
        RoomObject o = selected.get();
        double step = fine ? 1 : toolbar.getGridSize();
        if (o instanceof RoomStructure s) {
            Direction wall = s.getWallSide();
            if (wall.isVertical()) {
                dy = 0;
            } else {
                dx = 0;
            }
        }
        if (dx == 0 && dy == 0) {
            return;
        }
        if (!session.execute(new MoveObjectCommand(room(), o.getId(), o.getX() + dx * step, o.getY() + dy * step))) {
            statusBar.setMessage("Cannot move " + o.getName() + " further: it would leave the room.",
                    StatusBar.Kind.ERROR);
        }
    }

    private void onScroll(ScrollEvent e) {
        if (!e.isShortcutDown()) {
            return;
        }
        double factor = e.getDeltaY() > 0 ? 1.1 : 1 / 1.1;
        toolbar.getZoomSlider().setValue(toolbar.getZoomSlider().getValue() * factor);
        e.consume();
    }

    private void onDragOver(DragEvent e) {
        if (e.getDragboard().hasString()
                && PalettePanel.parseDragPayload(e.getDragboard().getString()).isPresent()) {
            e.acceptTransferModes(TransferMode.COPY);
            statusBar.setCoordinates(canvasView.toRoomX(e.getX()), canvasView.toRoomY(e.getY()));
        }
        e.consume();
    }

    private void onDragDropped(DragEvent e) {
        Optional<ObjectType> type = e.getDragboard().hasString()
                ? PalettePanel.parseDragPayload(e.getDragboard().getString())
                : Optional.empty();
        type.ifPresent(t -> main.placeNewObject(t, canvasView.toRoomX(e.getX()), canvasView.toRoomY(e.getY())));
        e.setDropCompleted(type.isPresent());
        e.consume();
        canvasView.getCanvas().requestFocus();
    }

    private static Rect footprint(RoomObject o, double x, double y, int rotation) {
        boolean swap = rotation == 90 || rotation == 270;
        return new Rect(x, y, swap ? o.getHeight() : o.getWidth(), swap ? o.getWidth() : o.getHeight());
    }
}
