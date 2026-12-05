package view;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import javafx.geometry.VPos;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Affine;
import model.AirPurifier;
import model.Bed;
import model.Direction;
import model.Door;
import model.FloorLamp;
import model.Furniture;
import model.Rect;
import model.Room;
import model.RoomObject;
import model.RoomStructure;
import model.Window;
import view.render.RendererRegistry;

/**
 * The interactive 2D floor plan: a {@link Canvas} that draws the room, grid, walls, every object
 * (through {@link RendererRegistry}), and the editor overlays: selection, violation highlights,
 * collision warnings, drag previews and the optional Feng Shui overlay.
 *
 * <p>This class only <em>draws</em> and converts coordinates. Mouse and keyboard handling lives in
 * {@code controller.CanvasController}. Room coordinates are centimeters; canvas coordinates are
 * pixels: {@code px = MARGIN + cm * BASE_SCALE * zoom}.</p>
 */
public class RoomCanvasView extends Pane {

    /** Pixels per centimeter at 100 % zoom. */
    public static final double BASE_SCALE = 1.5;
    /** Smallest zoom factor. */
    public static final double MIN_ZOOM = 0.25;
    /** Largest zoom factor. */
    public static final double MAX_ZOOM = 3.0;
    /** Empty space around the room, in pixels, for walls and dimension labels. */
    public static final double MARGIN = 56;
    /** Tolerance (cm) when clicking thin doors and windows. */
    private static final double STRUCTURE_HIT_TOLERANCE = 6;
    private static final double WALL_PX = 8;
    private static final double MAJOR_GRID_CM = 100;

    private static final Color BACKDROP = Color.web("#e9edf4");
    private static final Color FLOOR = Color.web("#fbf8f2");
    private static final Color WALL = Color.web("#374151");
    private static final Color GRID_MINOR = Color.web("#1f2937", 0.06);
    private static final Color GRID_MAJOR = Color.web("#1f2937", 0.14);
    private static final Color DIMENSION_TEXT = Color.web("#64748b");
    private static final Color ACCENT = Color.web("#4f6bed");
    private static final Color LAMP_RING = Color.web("#f59e0b", 0.75);
    private static final Color LAMP_RING_FILL = Color.web("#ffd166", 0.12);
    private static final Color PURIFIER_RING = Color.web("#14b8a6", 0.75);
    private static final Color PURIFIER_RING_FILL = Color.web("#14b8a6", 0.07);
    private static final Color PROBLEM = Color.web("#e5484d");
    private static final Color HIGHLIGHT = Color.web("#ff8a00");
    private static final Color ENERGY = Color.web("#8b5cf6");
    private static final Color LABEL_BG = Color.web("#ffffff", 0.82);
    private static final Color LABEL_TEXT = Color.web("#1e293b");

    /**
     * A not-yet-committed placement shown while the user drags an object.
     *
     * @param objectId the dragged object's id
     * @param bounds   the footprint at the pointer position (cm)
     * @param rotation the rotation it would have
     * @param invalid  {@code true} if the placement collides or leaves the room
     */
    public record Preview(String objectId, Rect bounds, int rotation, boolean invalid) {
    }

    private final Canvas canvas = new Canvas(10, 10);
    private final RendererRegistry renderers;
    private Room room;
    private double zoom = 1.0;
    private boolean showGrid = true;
    private boolean fengShuiOverlay;
    private double gridSize = 10;
    private String selectedId;
    private Set<String> highlightedIds = Set.of();
    private Set<String> problemIds = Set.of();
    private Preview preview;

    /**
     * Creates an empty canvas view using the default renderers.
     */
    public RoomCanvasView() {
        this(RendererRegistry.createDefault());
    }

    /**
     * Creates an empty canvas view.
     *
     * @param renderers the renderers used to draw objects
     */
    public RoomCanvasView(RendererRegistry renderers) {
        this.renderers = Objects.requireNonNull(renderers);
        getStyleClass().add("room-canvas");
        canvas.setFocusTraversable(true);
        getChildren().add(canvas);
    }

    /**
     * Returns the underlying canvas so controllers can attach input handlers.
     *
     * @return the canvas
     */
    public Canvas getCanvas() {
        return canvas;
    }

    /**
     * Returns the renderer registry (also used for palette icons).
     *
     * @return the registry
     */
    public RendererRegistry getRenderers() {
        return renderers;
    }

    /**
     * Shows a room, resizing the canvas to fit it at the current zoom.
     *
     * @param room the room to draw
     */
    public void setRoom(Room room) {
        this.room = room;
        resizeCanvas();
        redraw();
    }

    /**
     * Returns the room being drawn.
     *
     * @return the room, or {@code null} before one is set
     */
    public Room getRoom() {
        return room;
    }

    /**
     * Sets the zoom factor (clamped to {@link #MIN_ZOOM}..{@link #MAX_ZOOM}) and redraws.
     *
     * @param zoom the zoom factor, 1.0 = 100 %
     */
    public void setZoom(double zoom) {
        this.zoom = Math.clamp(zoom, MIN_ZOOM, MAX_ZOOM);
        resizeCanvas();
        redraw();
    }

    /**
     * Returns the zoom factor.
     *
     * @return the zoom
     */
    public double getZoom() {
        return zoom;
    }

    /**
     * Computes the zoom that makes the whole room fit a viewport of the given size.
     *
     * @param viewportWidth  available width in pixels
     * @param viewportHeight available height in pixels
     * @return the fitting zoom, clamped to the allowed range
     */
    public double computeFitZoom(double viewportWidth, double viewportHeight) {
        if (room == null || viewportWidth <= 0 || viewportHeight <= 0) {
            return 1.0;
        }
        double zx = (viewportWidth - 2 * MARGIN) / (room.getWidth() * BASE_SCALE);
        double zy = (viewportHeight - 2 * MARGIN) / (room.getHeight() * BASE_SCALE);
        return Math.clamp(Math.min(zx, zy), MIN_ZOOM, MAX_ZOOM);
    }

    /**
     * Shows or hides the grid.
     *
     * @param showGrid {@code true} to draw grid lines
     */
    public void setShowGrid(boolean showGrid) {
        this.showGrid = showGrid;
        redraw();
    }

    /**
     * Sets the grid spacing used for drawing.
     *
     * @param gridSize spacing in cm
     */
    public void setGridSize(double gridSize) {
        this.gridSize = gridSize;
        redraw();
    }

    /**
     * Shows or hides the Feng Shui overlay (door energy paths and bed orientation markers).
     *
     * @param enabled {@code true} to draw the overlay
     */
    public void setFengShuiOverlay(boolean enabled) {
        this.fengShuiOverlay = enabled;
        redraw();
    }

    /**
     * Sets the selected object, drawn with a selection border.
     *
     * @param selectedId the id, or {@code null} for no selection
     */
    public void setSelectedId(String selectedId) {
        this.selectedId = selectedId;
        redraw();
    }

    /**
     * Sets the objects to highlight because the user clicked a violation.
     *
     * @param ids the ids to highlight
     */
    public void setHighlightedIds(Set<String> ids) {
        this.highlightedIds = Set.copyOf(ids);
        redraw();
    }

    /**
     * Sets the objects that overlap something or extend outside the room (drawn in translucent red).
     *
     * @param ids the problem ids
     */
    public void setProblemIds(Set<String> ids) {
        this.problemIds = Set.copyOf(ids);
    }

    /**
     * Sets or clears the drag preview.
     *
     * @param preview the preview, or {@code null} to clear it
     */
    public void setPreview(Preview preview) {
        this.preview = preview;
        redraw();
    }

    /**
     * Returns the current drag preview.
     *
     * @return the preview, or {@code null}
     */
    public Preview getPreview() {
        return preview;
    }

    /**
     * Returns the current scale.
     *
     * @return pixels per centimeter
     */
    public double getScale() {
        return BASE_SCALE * zoom;
    }

    /**
     * Converts a canvas x coordinate (pixels) to room centimeters.
     *
     * @param px canvas x
     * @return room x in cm
     */
    public double toRoomX(double px) {
        return (px - MARGIN) / getScale();
    }

    /**
     * Converts a canvas y coordinate (pixels) to room centimeters.
     *
     * @param py canvas y
     * @return room y in cm
     */
    public double toRoomY(double py) {
        return (py - MARGIN) / getScale();
    }

    /**
     * Finds the topmost object under a room point. Doors and windows are tested first with a small
     * tolerance because they are thin; then standing furniture from the last placed to the first;
     * floor coverings such as rugs last, because they are drawn underneath everything else.
     *
     * @param x room x (cm)
     * @param y room y (cm)
     * @return the object, or empty if the point is on empty floor
     */
    public Optional<RoomObject> objectAt(double x, double y) {
        if (room == null) {
            return Optional.empty();
        }
        var objects = room.getObjects();
        for (int i = objects.size() - 1; i >= 0; i--) {
            RoomObject o = objects.get(i);
            if (o instanceof RoomStructure && contains(o.getBounds(), x, y, STRUCTURE_HIT_TOLERANCE)) {
                return Optional.of(o);
            }
        }
        for (int i = objects.size() - 1; i >= 0; i--) {
            RoomObject o = objects.get(i);
            if (o instanceof Furniture f && !f.isFloorCovering() && contains(o.getBounds(), x, y, 0)) {
                return Optional.of(o);
            }
        }
        for (int i = objects.size() - 1; i >= 0; i--) {
            RoomObject o = objects.get(i);
            if (o instanceof Furniture f && f.isFloorCovering() && contains(o.getBounds(), x, y, 0)) {
                return Optional.of(o);
            }
        }
        return Optional.empty();
    }

    /**
     * Renders a clean image of the plan for PNG export (no selection, highlights or drag preview).
     *
     * @return the snapshot
     */
    public WritableImage snapshotForExport() {
        String savedSelection = selectedId;
        Set<String> savedHighlights = highlightedIds;
        Preview savedPreview = preview;
        selectedId = null;
        highlightedIds = Set.of();
        preview = null;
        redraw();
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(BACKDROP);
        WritableImage image = canvas.snapshot(params, null);
        selectedId = savedSelection;
        highlightedIds = savedHighlights;
        preview = savedPreview;
        redraw();
        return image;
    }

    /**
     * Repaints everything.
     */
    public void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setTransform(new Affine());
        gc.setFill(BACKDROP);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        if (room == null) {
            return;
        }
        double s = getScale();
        double rw = room.getWidth() * s;
        double rh = room.getHeight() * s;

        gc.setFill(Color.web("#0f172a", 0.10));
        gc.fillRoundRect(MARGIN - WALL_PX + 3, MARGIN - WALL_PX + 6, rw + 2 * WALL_PX, rh + 2 * WALL_PX, 8, 8);
        gc.setFill(FLOOR);
        gc.fillRect(MARGIN, MARGIN, rw, rh);
        if (showGrid) {
            drawGrid(gc, rw, rh);
        }
        gc.setStroke(WALL);
        gc.setLineWidth(WALL_PX);
        gc.strokeRect(MARGIN - WALL_PX / 2, MARGIN - WALL_PX / 2, rw + WALL_PX, rh + WALL_PX);
        drawDimensions(gc, rw, rh);

        if (fengShuiOverlay) {
            drawEnergyPaths(gc);
        }
        for (Furniture f : room.getFurniture()) {
            if (f.isFloorCovering()) {
                drawObject(gc, f);
            }
        }
        for (Furniture f : room.getFurniture()) {
            if (!f.isFloorCovering()) {
                drawObject(gc, f);
            }
        }
        for (RoomStructure structure : room.getObjectsOfType(RoomStructure.class)) {
            drawWallOpening(gc, structure);
            drawObject(gc, structure);
        }
        for (RoomObject o : room.getObjects()) {
            if (problemIds.contains(o.getId()) && !isPreviewing(o)) {
                drawProblem(gc, o.getBounds());
            }
        }
        if (fengShuiOverlay) {
            drawBedMarkers(gc);
        }
        drawHighlights(gc);
        drawSelection(gc);
        drawPreview(gc);
    }

    private void resizeCanvas() {
        if (room == null) {
            return;
        }
        double w = room.getWidth() * getScale() + 2 * MARGIN;
        double h = room.getHeight() * getScale() + 2 * MARGIN;
        canvas.setWidth(w);
        canvas.setHeight(h);
        setMinSize(w, h);
        setPrefSize(w, h);
        setMaxSize(w, h);
    }

    private double px(double cmX) {
        return MARGIN + cmX * getScale();
    }

    private double py(double cmY) {
        return MARGIN + cmY * getScale();
    }

    private Rect toPixels(Rect cm) {
        return new Rect(px(cm.x()), py(cm.y()), cm.width() * getScale(), cm.height() * getScale());
    }

    private boolean isPreviewing(RoomObject o) {
        return preview != null && preview.objectId().equals(o.getId());
    }

    private void drawGrid(GraphicsContext gc, double rw, double rh) {
        boolean drawMinor = gridSize * getScale() >= 5;
        gc.setLineWidth(1);
        for (double x = 0; x <= room.getWidth() + 1e-6; x += gridSize) {
            boolean major = isMajor(x);
            if (major || drawMinor) {
                gc.setStroke(major ? GRID_MAJOR : GRID_MINOR);
                double p = Math.round(px(x)) + 0.5;
                gc.strokeLine(p, MARGIN, p, MARGIN + rh);
            }
        }
        for (double y = 0; y <= room.getHeight() + 1e-6; y += gridSize) {
            boolean major = isMajor(y);
            if (major || drawMinor) {
                gc.setStroke(major ? GRID_MAJOR : GRID_MINOR);
                double p = Math.round(py(y)) + 0.5;
                gc.strokeLine(MARGIN, p, MARGIN + rw, p);
            }
        }
    }

    private static boolean isMajor(double cm) {
        double r = cm % MAJOR_GRID_CM;
        return r < 1e-6 || MAJOR_GRID_CM - r < 1e-6;
    }

    private void drawDimensions(GraphicsContext gc, double rw, double rh) {
        gc.setFill(DIMENSION_TEXT);
        gc.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(formatCm(room.getWidth()), MARGIN + rw / 2, MARGIN - WALL_PX - 16);
        gc.save();
        gc.translate(MARGIN - WALL_PX - 18, MARGIN + rh / 2);
        gc.rotate(-90);
        gc.fillText(formatCm(room.getHeight()), 0, 0);
        gc.restore();
    }

    private static String formatCm(double cm) {
        return String.format("%.0f cm", cm);
    }

    private void drawObject(GraphicsContext gc, RoomObject o) {
        double alpha = isPreviewing(o) ? 0.3 : 1.0;
        drawObjectAt(gc, o, o.getBounds(), o.getRotation(), alpha);
    }

    private void drawObjectAt(GraphicsContext gc, RoomObject o, Rect boundsCm, int rotation, double alpha) {
        Rect b = toPixels(boundsCm);
        gc.save();
        gc.setGlobalAlpha(alpha);
        gc.translate(b.centerX(), b.centerY());
        gc.rotate(rotation);
        renderers.render(gc, o, o.getWidth() * getScale(), o.getHeight() * getScale());
        gc.restore();
        if (o instanceof Furniture && b.width() > 46 && b.height() > 22 && alpha > 0.5) {
            drawLabel(gc, o.getName(), b.centerX(), b.centerY());
        }
    }

    private void drawLabel(GraphicsContext gc, String text, double cx, double cy) {
        Font font = Font.font("System", FontWeight.SEMI_BOLD, 11);
        gc.setFont(font);
        double w = Math.min(text.length() * 6.4 + 12, 160);
        gc.setFill(LABEL_BG);
        gc.fillRoundRect(cx - w / 2, cy - 9, w, 18, 9, 9);
        gc.setFill(LABEL_TEXT);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(text, cx, cy, w - 8);
    }

    private void drawWallOpening(GraphicsContext gc, RoomStructure structure) {
        if (!structure.isMountedOnWall(room) || isPreviewing(structure)) {
            return;
        }
        Rect b = toPixels(structure.getBounds());
        Rect gap = structure.getWallSide().adjacentZone(b, WALL_PX + 1);
        gc.setFill(structure instanceof Window ? Color.web("#d4ecfc") : FLOOR);
        gc.fillRect(gap.x(), gap.y(), gap.width(), gap.height());
    }

    private void drawEnergyPaths(GraphicsContext gc) {
        for (Door door : room.getObjectsOfType(Door.class)) {
            Direction facing = door.getFacing();
            double depth = Math.max(0, room.distanceToWall(door.getBounds(), facing));
            Rect path = toPixels(facing.adjacentZone(door.getBounds(), depth));
            gc.setFill(Color.web("#8b5cf6", 0.09));
            gc.fillRect(path.x(), path.y(), path.width(), path.height());
            gc.setStroke(Color.web("#8b5cf6", 0.45));
            gc.setLineWidth(1.2);
            gc.setLineDashes(6, 5);
            gc.strokeRect(path.x(), path.y(), path.width(), path.height());
            gc.setLineDashes();
            gc.setFill(ENERGY);
            gc.setFont(Font.font("System", FontWeight.SEMI_BOLD, 10));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setTextBaseline(VPos.CENTER);
            gc.fillText("chi path", path.centerX(), path.centerY());
        }
    }

    private void drawBedMarkers(GraphicsContext gc) {
        for (Bed bed : room.getObjectsOfType(Bed.class)) {
            Rect b = toPixels(bed.getBounds());
            Direction foot = bed.getFootDirection();
            Rect headEdge = foot.opposite().adjacentZone(b, 0);
            gc.setStroke(ENERGY);
            gc.setLineWidth(4);
            gc.strokeLine(headEdge.x(), headEdge.y(), headEdge.right(), headEdge.bottom());
            double len = 26;
            double sx = b.centerX();
            double sy = b.centerY();
            double ex = sx + footDx(foot) * (b.width() / 2 + len);
            double ey = sy + footDy(foot) * (b.height() / 2 + len);
            gc.setLineWidth(2);
            gc.setLineDashes(4, 4);
            gc.strokeLine(sx, sy, ex, ey);
            gc.setLineDashes();
            double size = 7;
            double nx = -footDy(foot);
            double ny = footDx(foot);
            gc.setFill(ENERGY);
            gc.fillPolygon(
                    new double[] {ex + footDx(foot) * size, ex + nx * size, ex - nx * size},
                    new double[] {ey + footDy(foot) * size, ey + ny * size, ey - ny * size}, 3);
        }
    }

    private static double footDx(Direction d) {
        return d == Direction.EAST ? 1 : d == Direction.WEST ? -1 : 0;
    }

    private static double footDy(Direction d) {
        return d == Direction.SOUTH ? 1 : d == Direction.NORTH ? -1 : 0;
    }

    private void drawProblem(GraphicsContext gc, Rect boundsCm) {
        Rect b = toPixels(boundsCm);
        gc.setFill(Color.web("#e5484d", 0.22));
        gc.fillRect(b.x(), b.y(), b.width(), b.height());
        gc.setStroke(PROBLEM);
        gc.setLineWidth(2);
        gc.strokeRect(b.x(), b.y(), b.width(), b.height());
    }

    private void drawHighlights(GraphicsContext gc) {
        for (String id : highlightedIds) {
            room.findById(id).ifPresent(o -> {
                Rect b = toPixels(o.getBounds());
                gc.setStroke(HIGHLIGHT);
                gc.setLineWidth(3);
                gc.setLineDashes(8, 5);
                gc.strokeRoundRect(b.x() - 6, b.y() - 6, b.width() + 12, b.height() + 12, 10, 10);
                gc.setLineDashes();
                gc.setFill(Color.web("#ff8a00", 0.10));
                gc.fillRoundRect(b.x() - 6, b.y() - 6, b.width() + 12, b.height() + 12, 10, 10);
            });
        }
    }

    private void drawSelection(GraphicsContext gc) {
        if (selectedId == null) {
            return;
        }
        Optional<RoomObject> selected = room.findById(selectedId);
        if (selected.isEmpty()) {
            return;
        }
        Rect cm = preview != null && preview.objectId().equals(selectedId) ? preview.bounds() : selected.get().getBounds();
        drawCoverageRing(gc, selected.get(), cm);
        Rect b = toPixels(cm);
        double pad = 4;
        gc.setStroke(ACCENT);
        gc.setLineWidth(2);
        gc.strokeRoundRect(b.x() - pad, b.y() - pad, b.width() + 2 * pad, b.height() + 2 * pad, 6, 6);
        double hs = 7;
        double[][] corners = {
            {b.x() - pad, b.y() - pad}, {b.right() + pad, b.y() - pad},
            {b.x() - pad, b.bottom() + pad}, {b.right() + pad, b.bottom() + pad}
        };
        for (double[] c : corners) {
            gc.setFill(Color.WHITE);
            gc.fillRect(c[0] - hs / 2, c[1] - hs / 2, hs, hs);
            gc.setStroke(ACCENT);
            gc.setLineWidth(1.5);
            gc.strokeRect(c[0] - hs / 2, c[1] - hs / 2, hs, hs);
        }
    }

    /**
     * Shows the reach of a selected lamp (warm illumination circle) or air purifier (dashed teal
     * coverage ring), clipped to the room so the user can judge what it covers.
     */
    private void drawCoverageRing(GraphicsContext gc, RoomObject o, Rect boundsCm) {
        double radiusCm;
        Color fill;
        Color stroke;
        if (o instanceof FloorLamp lamp) {
            radiusCm = lamp.getLightRadiusCm();
            fill = LAMP_RING_FILL;
            stroke = LAMP_RING;
        } else if (o instanceof AirPurifier purifier) {
            radiusCm = purifier.getCoverageRadiusCm();
            fill = PURIFIER_RING_FILL;
            stroke = PURIFIER_RING;
        } else {
            return;
        }
        double r = radiusCm * getScale();
        double cx = px(boundsCm.centerX());
        double cy = py(boundsCm.centerY());
        gc.save();
        gc.beginPath();
        gc.rect(MARGIN, MARGIN, room.getWidth() * getScale(), room.getHeight() * getScale());
        gc.clip();
        gc.setFill(fill);
        gc.fillOval(cx - r, cy - r, 2 * r, 2 * r);
        gc.setStroke(stroke);
        gc.setLineWidth(1.5);
        gc.setLineDashes(8, 6);
        gc.strokeOval(cx - r, cy - r, 2 * r, 2 * r);
        gc.setLineDashes();
        gc.restore();
    }

    private void drawPreview(GraphicsContext gc) {
        if (preview == null) {
            return;
        }
        room.findById(preview.objectId()).ifPresent(o -> {
            drawObjectAt(gc, o, preview.bounds(), preview.rotation(), 0.9);
            Rect b = toPixels(preview.bounds());
            if (preview.invalid()) {
                drawProblem(gc, preview.bounds());
            } else {
                gc.setStroke(ACCENT);
                gc.setLineWidth(1.5);
                gc.setLineDashes(6, 4);
                gc.strokeRect(b.x(), b.y(), b.width(), b.height());
                gc.setLineDashes();
            }
        });
    }

    private static boolean contains(Rect r, double x, double y, double tolerance) {
        return x >= r.x() - tolerance && x <= r.right() + tolerance
                && y >= r.y() - tolerance && y <= r.bottom() + tolerance;
    }
}
