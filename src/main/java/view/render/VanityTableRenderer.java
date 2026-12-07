package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.VanityTable;

/**
 * Draws a vanity table from above: a light tabletop, an angled reflective mirror strip with shine
 * lines along the back edge, small organizer trays and a round cushioned stool tucked in at the
 * front, plus a chevron marking the seating/mirror-facing side.
 */
public class VanityTableRenderer implements ObjectRenderer<VanityTable> {

    private static final Color TOP = Color.web("#fdf2f8");
    private static final Color OUTLINE = Color.web("#9d6b84");
    private static final Color GLASS = Color.web("#cfe8f7");
    private static final Color GLASS_FRAME = Color.web("#78716c");
    private static final Color SHINE = Color.web("#ffffff", 0.9);
    private static final Color TRAY = Color.web("#f9a8d4");
    private static final Color BOTTLE = Color.web("#c084fc");
    private static final Color STOOL = Color.web("#f472b6");
    private static final Color FRONT = Color.web("#38bdf8");

    /**
     * Creates a stateless vanity table renderer.
     */
    public VanityTableRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, VanityTable table, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, 4, TOP, OUTLINE);

        double mirrorH = h * 0.22;
        double inset = w * 0.12;
        double[] xs = {left + inset, w / 2 - inset, w / 2 - inset * 1.4, left + inset * 1.4};
        double[] ys = {top + 2, top + 2, top + 2 + mirrorH, top + 2 + mirrorH};
        gc.setFill(GLASS);
        gc.fillPolygon(xs, ys, 4);
        gc.setStroke(GLASS_FRAME);
        gc.setLineWidth(1.2);
        gc.strokePolygon(xs, ys, 4);
        double mw = w - 2 * inset;
        RenderUtils.line(gc, left + inset + mw * 0.2, top + 2 + mirrorH * 0.85,
                left + inset + mw * 0.3, top + 2 + mirrorH * 0.15, 1.2, SHINE);
        RenderUtils.line(gc, left + inset + mw * 0.38, top + 2 + mirrorH * 0.85,
                left + inset + mw * 0.48, top + 2 + mirrorH * 0.15, 1.2, SHINE);

        double trayY = top + 2 + mirrorH + h * 0.08;
        double trayH = h * 0.18;
        RenderUtils.roundedBox(gc, left + w * 0.08, trayY, w * 0.18, trayH, 2, TRAY, OUTLINE);
        RenderUtils.roundedBox(gc, w / 2 - w * 0.26, trayY, w * 0.18, trayH, 2, TRAY, OUTLINE);
        double bottle = Math.max(2, trayH * 0.5);
        gc.setFill(BOTTLE);
        gc.fillOval(left + w * 0.11, trayY + trayH * 0.25, bottle, bottle);
        gc.fillOval(w / 2 - w * 0.2, trayY + trayH * 0.25, bottle, bottle);

        double stool = Math.min(w * 0.28, h * 0.4);
        gc.setFill(STOOL);
        gc.fillOval(-stool / 2, h / 2 - stool * 0.8, stool, stool);
        gc.setStroke(OUTLINE);
        gc.setLineWidth(1);
        gc.strokeOval(-stool / 2, h / 2 - stool * 0.8, stool, stool);
        RenderUtils.frontChevron(gc, 0, h / 2 + Math.max(5, h * 0.2), Math.max(4, h * 0.12), FRONT);
    }
}
