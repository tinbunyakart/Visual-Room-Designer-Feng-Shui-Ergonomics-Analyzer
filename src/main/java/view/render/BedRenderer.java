package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Bed;

/**
 * Draws a bed: frame, solid headboard at the top, pillows, and a folded blanket toward the foot.
 */
public class BedRenderer implements ObjectRenderer<Bed> {

    private static final Color FRAME = Color.web("#e3e9f5");
    private static final Color OUTLINE = Color.web("#55657f");
    private static final Color HEADBOARD = Color.web("#55657f");
    private static final Color PILLOW = Color.web("#ffffff");
    private static final Color BLANKET = Color.web("#8fa9dc");
    private static final Color BLANKET_FOLD = Color.web("#b8c9ec");
    /** Beds at least this wide (cm) get two pillows. */
    private static final double DOUBLE_BED_WIDTH = 120;

    /**
     * Creates a stateless bed renderer.
     */
    public BedRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Bed bed, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, 6, FRAME, OUTLINE);
        gc.setFill(HEADBOARD);
        gc.fillRoundRect(left, top, w, h * 0.07, 6, 6);

        int pillows = bed.getWidth() >= DOUBLE_BED_WIDTH ? 2 : 1;
        double margin = w * 0.07;
        double gap = w * 0.05;
        double pillowW = (w - 2 * margin - (pillows - 1) * gap) / pillows;
        double pillowY = top + h * 0.11;
        for (int i = 0; i < pillows; i++) {
            RenderUtils.roundedBox(gc, left + margin + i * (pillowW + gap), pillowY, pillowW, h * 0.14, 6,
                    PILLOW, OUTLINE.deriveColor(0, 1, 1, 0.5));
        }
        double blanketTop = top + h * 0.33;
        RenderUtils.roundedBox(gc, left + 2, blanketTop, w - 4, h / 2 - blanketTop - 2, 5, BLANKET, null);
        gc.setFill(BLANKET_FOLD);
        gc.fillRect(left + 2, blanketTop, w - 4, h * 0.07);
    }
}
