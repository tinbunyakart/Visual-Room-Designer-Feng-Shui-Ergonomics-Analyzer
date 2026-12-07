package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import model.Door;

/**
 * Draws a door: the threshold in the wall, the open door leaf hinged on the left, and the swing arc.
 * Inward doors swing into the room (toward {@code +y}); outward doors swing away from it.
 */
public class DoorRenderer implements ObjectRenderer<Door> {

    private static final Color THRESHOLD = Color.web("#f4ead9");
    private static final Color FRAME = Color.web("#7a5a3a");
    private static final Color LEAF = Color.web("#8d6e4a");
    private static final Color ARC = Color.web("#8d6e4a", 0.75);
    private static final Color SWEEP = Color.web("#8d6e4a", 0.07);

    /**
     * Creates a stateless door renderer.
     */
    public DoorRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Door door, double w, double h) {
        gc.setFill(THRESHOLD);
        gc.fillRect(-w / 2, -h / 2, w, h);
        RenderUtils.line(gc, -w / 2, -h / 2, -w / 2, h / 2, 3, FRAME);
        RenderUtils.line(gc, w / 2, -h / 2, w / 2, h / 2, 3, FRAME);

        double hingeX = -w / 2;
        double hingeY = door.isInwardOpening() ? h / 2 : -h / 2;
        double leafEndY = door.isInwardOpening() ? hingeY + w : hingeY - w;
        double start = door.isInwardOpening() ? 270 : 0;

        gc.setFill(SWEEP);
        gc.fillArc(hingeX - w, hingeY - w, 2 * w, 2 * w, start, 90, ArcType.ROUND);
        gc.setStroke(ARC);
        gc.setLineWidth(1.3);
        gc.setLineDashes(5, 4);
        gc.strokeArc(hingeX - w, hingeY - w, 2 * w, 2 * w, start, 90, ArcType.OPEN);
        gc.setLineDashes();
        RenderUtils.line(gc, hingeX, hingeY, hingeX, leafEndY, 3.5, LEAF);
    }
}
