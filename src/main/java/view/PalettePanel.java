package view;

import java.util.Optional;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Tooltip;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseButton;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import model.Door;
import model.ObjectType;
import model.RoomObject;
import view.render.RendererRegistry;

/**
 * The left-hand palette: one collapsible group per {@link ObjectType.Category}, each a
 * {@link TilePane} of tiles with an icon drawn by the same renderers as the canvas. Clicking a tile
 * or dragging it onto the canvas adds that object to the room.
 */
public class PalettePanel extends VBox {

    /** Prefix of the drag-and-drop text payload, followed by the {@link ObjectType} constant name. */
    public static final String DRAG_PREFIX = "roomdesigner:";
    private static final double ICON_WIDTH = 64;
    private static final double ICON_HEIGHT = 48;
    private static final double TILE_WIDTH = 96;

    private final RendererRegistry renderers;
    private Consumer<ObjectType> onTypeChosen = type -> { };

    /**
     * Builds the palette.
     *
     * @param renderers renderers used to draw the tile icons
     */
    public PalettePanel(RendererRegistry renderers) {
        this.renderers = renderers;
        getStyleClass().addAll("side-panel", "palette");
        setSpacing(12);
        setPrefWidth(250);
        setMinWidth(250);

        Label title = new Label("Palette");
        title.getStyleClass().add("panel-title");
        Label hint = new Label("Click to add, or drag onto the room.");
        hint.getStyleClass().add("muted");
        hint.setWrapText(true);
        getChildren().addAll(title, hint);

        for (ObjectType.Category category : ObjectType.Category.values()) {
            TilePane tiles = new TilePane(8, 8);
            tiles.setPrefColumns(2);
            tiles.setPrefTileWidth(TILE_WIDTH);
            tiles.setMaxWidth(Double.MAX_VALUE);
            tiles.setPadding(new Insets(6, 0, 6, 0));
            tiles.getStyleClass().add("palette-tiles");
            for (ObjectType type : ObjectType.inCategory(category)) {
                tiles.getChildren().add(createTile(type));
            }
            TitledPane group = new TitledPane(category.getDisplayName(), tiles);
            group.getStyleClass().add("palette-group");
            group.setCollapsible(true);
            group.setMaxWidth(Double.MAX_VALUE);
            getChildren().add(group);
        }
    }

    /**
     * Sets the action run when a tile is clicked.
     *
     * @param handler receives the chosen type
     */
    public void setOnTypeChosen(Consumer<ObjectType> handler) {
        this.onTypeChosen = handler == null ? type -> { } : handler;
    }

    /**
     * Decodes a drag-and-drop payload created by this palette.
     *
     * @param payload the dragboard string, may be null
     * @return the object type, or empty if the payload did not come from the palette
     */
    public static Optional<ObjectType> parseDragPayload(String payload) {
        if (payload == null || !payload.startsWith(DRAG_PREFIX)) {
            return Optional.empty();
        }
        return ObjectType.fromName(payload.substring(DRAG_PREFIX.length()));
    }

    private VBox createTile(ObjectType type) {
        Canvas icon = createIcon(type);
        Label name = new Label(type.getDisplayName());
        name.getStyleClass().add("palette-tile-label");
        VBox tile = new VBox(4, icon, name);
        tile.setAlignment(Pos.CENTER);
        tile.getStyleClass().add("palette-tile");
        Tooltip.install(tile, new Tooltip(String.format("%s - %.0f x %.0f cm%nClick to add, or drag onto the room",
                type.getDisplayName(), type.getDefaultWidth(), type.getDefaultHeight())));

        tile.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.isStillSincePress()) {
                onTypeChosen.accept(type);
            }
        });
        tile.setOnDragDetected(e -> {
            Dragboard board = tile.startDragAndDrop(TransferMode.COPY);
            ClipboardContent content = new ClipboardContent();
            content.putString(DRAG_PREFIX + type.name());
            board.setContent(content);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            board.setDragView(icon.snapshot(params, null));
            e.consume();
        });
        return tile;
    }

    private Canvas createIcon(ObjectType type) {
        Canvas canvas = new Canvas(ICON_WIDTH, ICON_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        RoomObject sample = type.create(0, 0, 0);
        boolean door = sample instanceof Door;
        double visualHeight = door ? sample.getHeight() + sample.getWidth() : sample.getHeight();
        double scale = Math.min((ICON_WIDTH - 10) / sample.getWidth(), (ICON_HEIGHT - 10) / visualHeight);
        double offsetY = door ? -sample.getWidth() * scale / 2 : 0;
        gc.translate(ICON_WIDTH / 2, ICON_HEIGHT / 2 + offsetY);
        renderers.render(gc, sample, sample.getWidth() * scale, sample.getHeight() * scale);
        return canvas;
    }
}
