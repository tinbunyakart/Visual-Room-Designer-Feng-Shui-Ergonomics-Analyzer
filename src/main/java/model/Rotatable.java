package model;

/**
 * Capability of an object that can be turned in 90-degree steps on the floor plan.
 *
 * <p>Rotation is restricted to 0, 90, 180 and 270 degrees so footprints stay axis-aligned
 * against the room's walls. The interface exposes only <em>queries</em>; the actual rotation
 * is applied through {@link Room#rotateObject(String, int)} so the room can reject a rotation
 * that would push the object outside its walls.</p>
 */
public interface Rotatable {

    /** Size of one rotation step in degrees. */
    int QUARTER_TURN = 90;

    /** Number of degrees in a full turn. */
    int FULL_TURN = 360;

    /**
     * Returns the current clockwise rotation.
     *
     * @return 0, 90, 180 or 270
     */
    int getRotation();

    /**
     * Returns the direction the object's front side faces at its current rotation.
     *
     * @return the facing direction
     */
    Direction getFacing();

    /**
     * Predicts the footprint the object would occupy if rotated (around its center) to the
     * given angle, without changing the object.
     *
     * @param degrees target rotation; any multiple of 90 (it is normalized)
     * @return the predicted bounds
     * @throws IllegalArgumentException if {@code degrees} is not a multiple of 90
     */
    Rect getBoundsAfterRotation(int degrees);

    /**
     * Normalizes an angle to one of 0, 90, 180 or 270.
     *
     * @param degrees any multiple of 90, including negative values
     * @return the equivalent angle in {@code [0, 360)}
     * @throws IllegalArgumentException if {@code degrees} is not a multiple of 90
     */
    static int normalizeRotation(int degrees) {
        if (degrees % QUARTER_TURN != 0) {
            throw new IllegalArgumentException("Rotation must be a multiple of 90 degrees: " + degrees);
        }
        return Math.floorMod(degrees, FULL_TURN);
    }
}
