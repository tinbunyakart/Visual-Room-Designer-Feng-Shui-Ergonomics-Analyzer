package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.TVStand;

/**
 * Draws a TV stand: a dark media console with cabinet doors, a thin black TV screen bar near the
 * back with a light front edge, and a chevron showing which way the screen faces.
 */
public class TVStandRenderer implements ObjectRenderer<TVStand> {

    private static final Color CONSOLE = Color.web("#6b5b4f");
    private static final Color OUTLINE = Color.web("#3e342c");
    private static final Color SCREEN = Color.web("#111827");
    private static final Color SCREEN_EDGE = Color.web("#60a5fa");
    private static final Color FRONT = Color.web("#60a5fa");

    /**
     * Creates a stateless TV stand renderer.
     */
    public TVStandRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, TVStand stand, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, 4, CONSOLE, OUTLINE);
        RenderUtils.line(gc, -w / 6, top + h * 0.45, -w / 6, h / 2 - 3, 1, OUTLINE);
        RenderUtils.line(gc, w / 6, top + h * 0.45, w / 6, h / 2 - 3, 1, OUTLINE);

        double screenW = w * 0.8;
        double screenH = Math.max(3, h * 0.16);
        double screenY = top + h * 0.18;
        gc.setFill(SCREEN);
        gc.fillRoundRect(-screenW / 2, screenY, screenW, screenH, 3, 3);
        RenderUtils.line(gc, -screenW / 2 + 2, screenY + screenH, screenW / 2 - 2, screenY + screenH, 1.5, SCREEN_EDGE);
        gc.setFill(SCREEN);
        gc.fillRect(-w * 0.04, screenY + screenH, w * 0.08, h * 0.12);
        RenderUtils.frontChevron(gc, 0, h / 2 + Math.max(5, h * 0.14), Math.max(4, h * 0.1), FRONT);
    }
}
