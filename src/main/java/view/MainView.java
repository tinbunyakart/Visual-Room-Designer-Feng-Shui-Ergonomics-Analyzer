package view;

import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Root layout of the main window: menu bar on top, palette on the left, toolbar and scrollable
 * canvas in the center, inspector on the right, and the status bar at the bottom.
 */
public class MainView extends BorderPane {

    private final AppMenuBar menuBar = new AppMenuBar();
    private final RoomCanvasView canvasView = new RoomCanvasView();
    private final CanvasToolbar toolbar = new CanvasToolbar();
    private final PalettePanel palette = new PalettePanel(canvasView.getRenderers());
    private final InspectorPanel inspector = new InspectorPanel();
    private final StatusBar statusBar = new StatusBar();
    private final ScrollPane canvasScroll;

    /**
     * Builds the layout.
     */
    public MainView() {
        getStyleClass().add("main-view");

        StackPane canvasHolder = new StackPane(canvasView);
        canvasHolder.getStyleClass().add("canvas-holder");
        canvasScroll = new ScrollPane(canvasHolder);
        canvasScroll.getStyleClass().add("canvas-scroll");
        canvasScroll.setPannable(false);
        canvasScroll.viewportBoundsProperty().addListener((obs, old, bounds) ->
                canvasHolder.setMinSize(bounds.getWidth(), bounds.getHeight()));
        VBox center = new VBox(toolbar, canvasScroll);
        VBox.setVgrow(canvasScroll, Priority.ALWAYS);

        ScrollPane paletteScroll = sideScroll(palette);
        ScrollPane inspectorScroll = sideScroll(inspector);
        inspectorScroll.setMinWidth(320);

        setTop(menuBar);
        setLeft(paletteScroll);
        setCenter(center);
        setRight(inspectorScroll);
        setBottom(statusBar);
    }

    private static ScrollPane sideScroll(javafx.scene.Node content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("side-scroll");
        return scroll;
    }

    /**
     * Returns the menu bar.
     *
     * @return the menu bar
     */
    public AppMenuBar getAppMenuBar() {
        return menuBar;
    }

    /**
     * Returns the canvas view.
     *
     * @return the canvas view
     */
    public RoomCanvasView getCanvasView() {
        return canvasView;
    }

    /**
     * Returns the scroll pane around the canvas (its viewport is used to fit the zoom).
     *
     * @return the scroll pane
     */
    public ScrollPane getCanvasScroll() {
        return canvasScroll;
    }

    /**
     * Returns the canvas toolbar.
     *
     * @return the toolbar
     */
    public CanvasToolbar getToolbar() {
        return toolbar;
    }

    /**
     * Returns the palette.
     *
     * @return the palette
     */
    public PalettePanel getPalette() {
        return palette;
    }

    /**
     * Returns the inspector.
     *
     * @return the inspector
     */
    public InspectorPanel getInspector() {
        return inspector;
    }

    /**
     * Returns the status bar.
     *
     * @return the status bar
     */
    public StatusBar getStatusBar() {
        return statusBar;
    }
}
