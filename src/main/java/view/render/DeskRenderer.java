package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Desk;

/**
 * Draws a desk: wooden top, a monitor at the back, a keyboard toward the user, and an accent edge
 * plus chevron marking the front (seating) side.
 */
public class DeskRenderer implements ObjectRenderer<Desk> {

    private static final Color WOOD = Color.web("#cfa57a");
    private static final Color OUTLINE = Color.web("#8a6440");
    private static final Color MONITOR = Color.web("#2f3640");
    private static final Color KEYBOARD = Color.web("#f3ece3");
    private static final Color FRONT = Color.web("#ff9f43");

    /**
     * Creates a stateless desk renderer.
     */
    public DeskRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Desk desk, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, 4, WOOD, OUTLINE);
        gc.setFill(MONITOR);
        gc.fillRoundRect(-w * 0.2, top + h * 0.12, w * 0.4, h * 0.12, 4, 4);
        gc.fillRect(-w * 0.03, top + h * 0.24, w * 0.06, h * 0.1);
        RenderUtils.roundedBox(gc, -w * 0.16, h * 0.02, w * 0.32, h * 0.16, 3, KEYBOARD, OUTLINE.deriveColor(0, 1, 1, 0.4));
        RenderUtils.line(gc, left + 3, h / 2, w / 2 - 3, h / 2, 3, FRONT);
        RenderUtils.frontChevron(gc, 0, h / 2 + Math.max(5, h * 0.12), Math.max(4, h * 0.08), FRONT);
    }
}
