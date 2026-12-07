package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.DiningTable;

/**
 * Draws a dining table: a wooden top with a table runner and one place setting (plate) per seat,
 * split between the back and front long sides, with an accent edge on the front.
 */
public class DiningTableRenderer implements ObjectRenderer<DiningTable> {

    private static final Color WOOD = Color.web("#b9895f");
    private static final Color OUTLINE = Color.web("#7a5534");
    private static final Color RUNNER = Color.web("#e9dcc8");
    private static final Color PLATE = Color.web("#ffffff");
    private static final Color FRONT = Color.web("#ff9f43");

    /**
     * Creates a stateless dining table renderer.
     */
    public DiningTableRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, DiningTable table, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, 5, WOOD, OUTLINE);
        gc.setFill(RUNNER);
        gc.fillRect(left + w * 0.08, -h * 0.08, w * 0.84, h * 0.16);

        int seats = table.getSeatCount();
        int back = seats / 2;
        int front = seats - back;
        double r = Math.min(h * 0.14, w * 0.08);
        drawPlates(gc, back, w, top + h * 0.22, r);
        drawPlates(gc, front, w, h / 2 - h * 0.22, r);
        RenderUtils.line(gc, left + 3, h / 2, w / 2 - 3, h / 2, 3, FRONT);
    }

    private static void drawPlates(GraphicsContext gc, int count, double w, double cy, double r) {
        if (count <= 0) {
            return;
        }
        double slot = w / count;
        gc.setStroke(Color.web("#9aa5b1"));
        gc.setLineWidth(1);
        for (int i = 0; i < count; i++) {
            double cx = -w / 2 + slot * (i + 0.5);
            gc.setFill(PLATE);
            gc.fillOval(cx - r, cy - r, r * 2, r * 2);
            gc.strokeOval(cx - r, cy - r, r * 2, r * 2);
        }
    }
}
