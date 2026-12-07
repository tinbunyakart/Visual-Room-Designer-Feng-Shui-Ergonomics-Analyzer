package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.CoffeeTable;

/**
 * Draws a coffee table: an oval or rectangular glass-and-wood tabletop with an inner inset, a
 * small tray and a mug.
 */
public class CoffeeTableRenderer implements ObjectRenderer<CoffeeTable> {

    private static final Color WOOD = Color.web("#a47551");
    private static final Color INSET = Color.web("#d8c3a5");
    private static final Color OUTLINE = Color.web("#6b4a2f");
    private static final Color MUG = Color.web("#ffffff");

    /**
     * Creates a stateless coffee table renderer.
     */
    public CoffeeTableRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, CoffeeTable table, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        double inset = Math.min(w, h) * 0.12;
        gc.setStroke(OUTLINE);
        gc.setLineWidth(1.2);
        if (table.isRounded()) {
            gc.setFill(WOOD);
            gc.fillOval(left, top, w, h);
            gc.strokeOval(left, top, w, h);
            gc.setFill(INSET);
            gc.fillOval(left + inset, top + inset, w - 2 * inset, h - 2 * inset);
        } else {
            RenderUtils.roundedBox(gc, left, top, w, h, 6, WOOD, OUTLINE);
            RenderUtils.roundedBox(gc, left + inset, top + inset, w - 2 * inset, h - 2 * inset, 4, INSET, null);
        }
        double r = Math.min(w, h) * 0.1;
        gc.setFill(MUG);
        gc.fillOval(w * 0.12 - r, -r, r * 2, r * 2);
        gc.strokeOval(w * 0.12 - r, -r, r * 2, r * 2);
        RenderUtils.roundedBox(gc, -w * 0.25, -h * 0.12, w * 0.22, h * 0.24, 3, OUTLINE.deriveColor(0, 1, 1, 0.35), null);
    }
}
