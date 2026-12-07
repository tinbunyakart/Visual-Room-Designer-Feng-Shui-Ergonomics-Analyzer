package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Window;

/**
 * Draws a window as a glazed frame set in the wall: glass fill, frame outline, double-glazing lines,
 * a center mullion, and a sill on the room side.
 */
public class WindowRenderer implements ObjectRenderer<Window> {

    private static final Color GLASS = Color.web("#d4ecfc");
    private static final Color FRAME = Color.web("#4f7ea3");
    private static final Color SILL = Color.web("#9fb8cc");

    /**
     * Creates a stateless window renderer.
     */
    public WindowRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Window window, double w, double h) {
        gc.setFill(GLASS);
        gc.fillRect(-w / 2, -h / 2, w, h);
        gc.setStroke(FRAME);
        gc.setLineWidth(2);
        gc.strokeRect(-w / 2, -h / 2, w, h);
        RenderUtils.line(gc, -w / 2, -h / 6, w / 2, -h / 6, 1, FRAME);
        RenderUtils.line(gc, -w / 2, h / 6, w / 2, h / 6, 1, FRAME);
        RenderUtils.line(gc, 0, -h / 2, 0, h / 2, 2, FRAME);
        RenderUtils.line(gc, -w / 4, -h / 2, -w / 4, h / 2, 1, FRAME);
        RenderUtils.line(gc, w / 4, -h / 2, w / 4, h / 2, 1, FRAME);
        RenderUtils.line(gc, -w / 2 - 2, h / 2 + 1.5, w / 2 + 2, h / 2 + 1.5, 3, SILL);
    }
}
