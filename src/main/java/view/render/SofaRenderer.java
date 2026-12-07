package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Sofa;

/**
 * Draws a sofa: backrest at the rear, armrests on both sides, and one seat cushion per seat.
 */
public class SofaRenderer implements ObjectRenderer<Sofa> {

    private static final Color BASE = Color.web("#6fb7ae");
    private static final Color BACK = Color.web("#3f8f86");
    private static final Color CUSHION = Color.web("#8fd0c7");
    private static final Color OUTLINE = Color.web("#2e6f68");

    /**
     * Creates a stateless sofa renderer.
     */
    public SofaRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Sofa sofa, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, 10, BASE, OUTLINE);
        double backH = h * 0.28;
        double armW = w * 0.09;
        RenderUtils.roundedBox(gc, left, top, w, backH, 10, BACK, null);
        RenderUtils.roundedBox(gc, left, top, armW, h, 8, BACK, null);
        RenderUtils.roundedBox(gc, w / 2 - armW, top, armW, h, 8, BACK, null);

        int seats = sofa.getSeatCount();
        double seatLeft = left + armW + 2;
        double seatW = (w - 2 * armW - 4) / seats;
        for (int i = 0; i < seats; i++) {
            RenderUtils.roundedBox(gc, seatLeft + i * seatW + 1, top + backH + 2, seatW - 2, h - backH - 5, 6,
                    CUSHION, OUTLINE.deriveColor(0, 1, 1, 0.5));
        }
    }
}
