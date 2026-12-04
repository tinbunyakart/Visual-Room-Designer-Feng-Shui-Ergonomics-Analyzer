package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;

/**
 * Small drawing helpers shared by the renderers.
 */
final class RenderUtils {

    private RenderUtils() {
    }

    /**
     * Fills and strokes a rounded rectangle.
     *
     * @param gc     the graphics context
     * @param x      left
     * @param y      top
     * @param w      width
     * @param h      height
     * @param radius corner radius
     * @param fill   fill color
     * @param stroke stroke color, or {@code null} for none
     */
    static void roundedBox(GraphicsContext gc, double x, double y, double w, double h, double radius,
                           Color fill, Color stroke) {
        double r = Math.min(radius, Math.min(w, h) / 2.0);
        gc.setFill(fill);
        gc.fillRoundRect(x, y, w, h, r * 2, r * 2);
        if (stroke != null) {
            gc.setStroke(stroke);
            gc.setLineWidth(1.2);
            gc.strokeRoundRect(x, y, w, h, r * 2, r * 2);
        }
    }

    /**
     * Strokes a line with round caps.
     *
     * @param gc    the graphics context
     * @param x1    start x
     * @param y1    start y
     * @param x2    end x
     * @param y2    end y
     * @param width line width
     * @param color line color
     */
    static void line(GraphicsContext gc, double x1, double y1, double x2, double y2, double width, Color color) {
        gc.setStroke(color);
        gc.setLineWidth(width);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokeLine(x1, y1, x2, y2);
    }

    /**
     * Fills a small triangle pointing toward {@code +y}, used to mark an object's front.
     *
     * @param gc    the graphics context
     * @param cx    tip x
     * @param tipY  tip y
     * @param size  half-width of the base
     * @param color fill color
     */
    static void frontChevron(GraphicsContext gc, double cx, double tipY, double size, Color color) {
        gc.setFill(color);
        gc.fillPolygon(new double[] {cx - size, cx + size, cx}, new double[] {tipY - size, tipY - size, tipY}, 3);
    }
}
