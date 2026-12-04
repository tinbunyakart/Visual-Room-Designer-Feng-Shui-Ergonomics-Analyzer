package view.render;

import javafx.scene.canvas.GraphicsContext;
import model.RoomObject;

/**
 * Draws one kind of room object.
 *
 * <p>The caller has already translated the graphics context to the center of the object's footprint
 * and rotated it by the object's rotation. The renderer therefore always draws the
 * <em>unrotated</em> object centered on the origin, spanning {@code [-w/2, w/2] x [-h/2, h/2]},
 * with the front side toward {@code +y} (down), matching the model's rotation-0 convention.</p>
 *
 * @param <T> the object type this renderer draws
 */
@FunctionalInterface
public interface ObjectRenderer<T extends RoomObject> {

    /**
     * Draws the object in local coordinates.
     *
     * @param gc     the graphics context, already transformed
     * @param object the object to draw
     * @param w      unrotated width in pixels
     * @param h      unrotated height in pixels
     */
    void render(GraphicsContext gc, T object, double w, double h);
}
