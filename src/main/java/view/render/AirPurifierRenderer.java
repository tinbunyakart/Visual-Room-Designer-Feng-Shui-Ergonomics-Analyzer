package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.AirPurifier;

/**
 * Draws an air purifier from above: a sleek white rounded body, a circular top vent with
 * horizontal grill lines, and a small teal status light on the front. The coverage radius is
 * drawn as a dashed ring by the canvas while the purifier is selected.
 */
public class AirPurifierRenderer implements ObjectRenderer<AirPurifier> {

    private static final Color BODY = Color.web("#f8fafc");
    private static final Color OUTLINE = Color.web("#64748b");
    private static final Color VENT = Color.web("#e2e8f0");
    private static final Color GRILL = Color.web("#94a3b8");
    private static final Color STATUS = Color.web("#14b8a6");

    /**
     * Creates a stateless air purifier renderer.
     */
    public AirPurifierRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, AirPurifier purifier, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, Math.min(w, h) * 0.35, BODY, OUTLINE);

        double vr = Math.min(w, h) * 0.34;
        gc.setFill(VENT);
        gc.fillOval(-vr, -vr, vr * 2, vr * 2);
        gc.setStroke(OUTLINE);
        gc.setLineWidth(1);
        gc.strokeOval(-vr, -vr, vr * 2, vr * 2);
        int lines = 5;
        for (int i = 1; i <= lines; i++) {
            double y = -vr + i * (2 * vr) / (lines + 1);
            double half = Math.sqrt(Math.max(0, vr * vr - y * y)) * 0.85;
            RenderUtils.line(gc, -half, y, half, y, 1, GRILL);
        }
        double led = Math.max(2, Math.min(w, h) * 0.07);
        gc.setFill(STATUS);
        gc.fillOval(-led / 2, h / 2 - led * 2.2, led, led);
    }
}
