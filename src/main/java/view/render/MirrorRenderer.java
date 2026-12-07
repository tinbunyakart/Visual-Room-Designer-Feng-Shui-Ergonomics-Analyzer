package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Mirror;

/**
 * Draws a standing mirror: a slim frame on a stand, a light-blue glass panel toward the front with
 * angled reflection lines, and a chevron showing which way the glass faces.
 */
public class MirrorRenderer implements ObjectRenderer<Mirror> {

    private static final Color STAND = Color.web("#d6d3d1");
    private static final Color FRAME = Color.web("#78716c");
    private static final Color GLASS = Color.web("#cfe8f7");
    private static final Color SHINE = Color.web("#ffffff", 0.9);
    private static final Color FRONT = Color.web("#38bdf8");

    /**
     * Creates a stateless mirror renderer.
     */
    public MirrorRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Mirror mirror, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left + w * 0.15, top, w * 0.7, h * 0.55, 3, STAND, FRAME);
        double glassTop = h / 2 - h * 0.4;
        RenderUtils.roundedBox(gc, left, glassTop, w, h * 0.4, 3, GLASS, FRAME);
        double gh = h * 0.4;
        RenderUtils.line(gc, left + w * 0.18, glassTop + gh * 0.8, left + w * 0.38, glassTop + gh * 0.2, 1.5, SHINE);
        RenderUtils.line(gc, left + w * 0.34, glassTop + gh * 0.8, left + w * 0.54, glassTop + gh * 0.2, 1.5, SHINE);
        RenderUtils.line(gc, left + w * 0.62, glassTop + gh * 0.8, left + w * 0.72, glassTop + gh * 0.5, 1.2, SHINE);
        RenderUtils.frontChevron(gc, 0, h / 2 + Math.max(5, h * 0.2), Math.max(4, h * 0.14), FRONT);
    }
}
