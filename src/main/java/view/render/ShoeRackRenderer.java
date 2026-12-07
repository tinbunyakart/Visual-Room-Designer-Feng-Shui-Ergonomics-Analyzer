package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.ShoeRack;

/**
 * Draws a shoe rack from above: a wooden frame with one horizontal slat per tier, a few pairs of
 * shoes resting on the slats, a thick highlighted front edge, and a chevron marking the open
 * access side.
 */
public class ShoeRackRenderer implements ObjectRenderer<ShoeRack> {

    private static final Color FRAME = Color.web("#d8b98c");
    private static final Color OUTLINE = Color.web("#6b4f2c");
    private static final Color SLAT = Color.web("#a47b4a");
    private static final Color FRONT_EDGE = Color.web("#8b5e34");
    private static final Color[] SHOES = {Color.web("#334155"), Color.web("#b91c1c"), Color.web("#0f766e")};
    private static final Color FRONT = Color.web("#f59e0b");

    /**
     * Creates a stateless shoe rack renderer.
     */
    public ShoeRackRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, ShoeRack rack, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, 2, FRAME, OUTLINE);

        int tiers = Math.max(1, rack.getTierCount());
        double step = h / (tiers + 1);
        for (int i = 1; i <= tiers; i++) {
            RenderUtils.line(gc, left + 3, top + i * step, w / 2 - 3, top + i * step, 1.6, SLAT);
        }
        int pairs = Math.max(1, (int) (w / Math.max(1, h * 0.9)));
        double pairW = (w - 8) / pairs;
        double shoeW = Math.max(1.5, pairW * 0.18);
        double shoeH = h * 0.55;
        for (int p = 0; p < pairs; p++) {
            double cx = left + 4 + pairW * (p + 0.5);
            gc.setFill(SHOES[p % SHOES.length]);
            gc.fillRoundRect(cx - shoeW * 1.3, top + h * 0.2, shoeW, shoeH, shoeW, shoeW);
            gc.fillRoundRect(cx + shoeW * 0.3, top + h * 0.2, shoeW, shoeH, shoeW, shoeW);
        }
        RenderUtils.line(gc, left + 1, h / 2 - 1.5, w / 2 - 1, h / 2 - 1.5, 3, FRONT_EDGE);
        RenderUtils.frontChevron(gc, 0, h / 2 + Math.max(5, h * 0.25), Math.max(4, h * 0.16), FRONT);
    }
}
