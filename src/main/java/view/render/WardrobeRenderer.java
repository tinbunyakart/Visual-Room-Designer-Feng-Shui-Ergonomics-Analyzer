package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import model.Wardrobe;

/**
 * Draws a wardrobe: body with a solid back, two doors with handles on the front, and faint dashed
 * arcs showing how the doors swing open.
 */
public class WardrobeRenderer implements ObjectRenderer<Wardrobe> {

    private static final Color BODY = Color.web("#ead8b8");
    private static final Color OUTLINE = Color.web("#8d6e4a");
    private static final Color HANDLE = Color.web("#5c4630");
    private static final Color SWING = Color.web("#8d6e4a", 0.35);

    /**
     * Creates a stateless wardrobe renderer.
     */
    public WardrobeRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Wardrobe wardrobe, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, 3, BODY, OUTLINE);
        RenderUtils.line(gc, left, top + 1.5, w / 2, top + 1.5, 3, OUTLINE);
        RenderUtils.line(gc, 0, top + h * 0.12, 0, h / 2, 1.2, OUTLINE);
        RenderUtils.line(gc, left + 2, h / 2 - 2, w / 2 - 2, h / 2 - 2, 2.5, OUTLINE);
        gc.setFill(HANDLE);
        double r = Math.max(2, Math.min(w, h) * 0.05);
        gc.fillOval(-r * 2.5, h * 0.25 - r, r * 2, r * 2);
        gc.fillOval(r * 0.5, h * 0.25 - r, r * 2, r * 2);

        double leaf = w / 2;
        gc.setStroke(SWING);
        gc.setLineWidth(1);
        gc.setLineDashes(4, 4);
        gc.strokeArc(left - leaf, h / 2 - leaf, 2 * leaf, 2 * leaf, 270, 90, ArcType.OPEN);
        gc.strokeArc(w / 2 - leaf, h / 2 - leaf, 2 * leaf, 2 * leaf, 180, 90, ArcType.OPEN);
        gc.setLineDashes();
    }
}
