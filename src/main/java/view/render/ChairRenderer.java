package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Chair;

/**
 * Draws a chair: a rounded seat with the backrest at the rear (top).
 */
public class ChairRenderer implements ObjectRenderer<Chair> {

    private static final Color SEAT = Color.web("#b6c2cc");
    private static final Color BACK = Color.web("#6f8291");
    private static final Color OUTLINE = Color.web("#55687a");

    /**
     * Creates a stateless chair renderer.
     */
    public ChairRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Chair chair, double w, double h) {
        RenderUtils.roundedBox(gc, -w / 2 + w * 0.06, -h / 2 + h * 0.12, w * 0.88, h * 0.86, 8, SEAT, OUTLINE);
        RenderUtils.roundedBox(gc, -w / 2, -h / 2, w, h * 0.24, 6, BACK, null);
    }
}
