package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Nightstand;

/**
 * Draws a nightstand: a small wooden top with a round lamp at the back and one handle line per
 * drawer along the front (drawer) edge.
 */
public class NightstandRenderer implements ObjectRenderer<Nightstand> {

    private static final Color WOOD = Color.web("#c89f76");
    private static final Color OUTLINE = Color.web("#7f5b39");
    private static final Color LAMP_SHADE = Color.web("#fff3c4");
    private static final Color LAMP_GLOW = Color.web("#ffd166", 0.35);
    private static final Color HANDLE = Color.web("#5a3f26");

    /**
     * Creates a stateless nightstand renderer.
     */
    public NightstandRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Nightstand nightstand, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, 4, WOOD, OUTLINE);

        double r = Math.min(w, h) * 0.22;
        double cy = top + h * 0.38;
        gc.setFill(LAMP_GLOW);
        gc.fillOval(-r * 1.5, cy - r * 1.5, r * 3, r * 3);
        gc.setFill(LAMP_SHADE);
        gc.fillOval(-r, cy - r, r * 2, r * 2);
        gc.setStroke(OUTLINE);
        gc.setLineWidth(1);
        gc.strokeOval(-r, cy - r, r * 2, r * 2);
        gc.setFill(OUTLINE);
        gc.fillOval(-r * 0.25, cy - r * 0.25, r * 0.5, r * 0.5);

        int drawers = nightstand.getDrawerCount();
        if (drawers > 0) {
            double slot = w * 0.7 / drawers;
            for (int i = 0; i < drawers; i++) {
                double cx = -w * 0.35 + slot * (i + 0.5);
                RenderUtils.line(gc, cx - slot * 0.25, h / 2 - h * 0.1, cx + slot * 0.25, h / 2 - h * 0.1, 2, HANDLE);
            }
        }
        RenderUtils.line(gc, left + 2, h / 2 - 1.5, w / 2 - 2, h / 2 - 1.5, 2, OUTLINE);
    }
}
