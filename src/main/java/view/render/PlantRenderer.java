package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Plant;

/**
 * Draws a potted plant from above: a round terracotta pot rim with soil, and a ring of leaves
 * radiating from the center.
 */
public class PlantRenderer implements ObjectRenderer<Plant> {

    private static final Color POT = Color.web("#c2703d");
    private static final Color POT_RIM = Color.web("#8c4a22");
    private static final Color SOIL = Color.web("#5b4636");
    private static final Color LEAF = Color.web("#3fa34d");
    private static final Color LEAF_LIGHT = Color.web("#7bc96f");
    private static final int LEAF_COUNT = 7;

    /**
     * Creates a stateless plant renderer.
     */
    public PlantRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Plant plant, double w, double h) {
        double d = Math.min(w, h);
        double r = d / 2;
        gc.setFill(POT);
        gc.fillOval(-r, -r, d, d);
        gc.setStroke(POT_RIM);
        gc.setLineWidth(1.5);
        gc.strokeOval(-r, -r, d, d);
        gc.setFill(SOIL);
        gc.fillOval(-r * 0.78, -r * 0.78, r * 1.56, r * 1.56);

        double leafLength = r * 0.85;
        double leafWidth = r * 0.38;
        for (int i = 0; i < LEAF_COUNT; i++) {
            gc.save();
            gc.rotate(i * 360.0 / LEAF_COUNT);
            gc.setFill(i % 2 == 0 ? LEAF : LEAF_LIGHT);
            gc.fillOval(-leafWidth / 2, -leafLength, leafWidth, leafLength);
            gc.restore();
        }
        gc.setFill(LEAF_LIGHT);
        gc.fillOval(-r * 0.15, -r * 0.15, r * 0.3, r * 0.3);
    }
}
