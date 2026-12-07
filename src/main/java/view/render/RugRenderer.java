package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Rug;

/**
 * Draws a rug: a soft woven field with a contrasting border, a subtle diamond pattern and fringe
 * along the two short ends. The canvas draws rugs before other furniture so they appear underneath.
 */
public class RugRenderer implements ObjectRenderer<Rug> {

    private static final Color FIELD = Color.web("#e8c4b8", 0.85);
    private static final Color BORDER = Color.web("#b5654f", 0.9);
    private static final Color PATTERN = Color.web("#b5654f", 0.3);
    private static final Color FRINGE = Color.web("#a0806f", 0.8);

    /**
     * Creates a stateless rug renderer.
     */
    public RugRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Rug rug, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, 3, FIELD, null);
        double band = Math.max(3, Math.min(w, h) * 0.07);
        gc.setStroke(BORDER);
        gc.setLineWidth(band * 0.6);
        gc.strokeRect(left + band, top + band, w - 2 * band, h - 2 * band);

        gc.setStroke(PATTERN);
        gc.setLineWidth(1);
        double innerW = w - 4 * band;
        double innerH = h - 4 * band;
        if (innerW > 0 && innerH > 0) {
            gc.strokePolygon(new double[] {0, innerW / 2, 0, -innerW / 2},
                    new double[] {-innerH / 2, 0, innerH / 2, 0}, 4);
            gc.strokePolygon(new double[] {0, innerW / 4, 0, -innerW / 4},
                    new double[] {-innerH / 4, 0, innerH / 4, 0}, 4);
        }

        double step = Math.max(4, h / 14);
        gc.setStroke(FRINGE);
        gc.setLineWidth(1);
        for (double y = top + step / 2; y < h / 2; y += step) {
            gc.strokeLine(left - 3, y, left, y);
            gc.strokeLine(w / 2, y, w / 2 + 3, y);
        }
    }
}
