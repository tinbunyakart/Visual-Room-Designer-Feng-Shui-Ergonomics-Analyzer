package model;

/**
 * Abstract base of fixed architectural elements mounted on a wall (doors and windows).
 *
 * <p>The unrotated {@code width} is the opening width along the wall and {@code height} is the
 * wall thickness it occupies. The facing direction points <em>into</em> the room: a structure at
 * rotation 0 faces south and is therefore mounted on the north wall. Structures are not priced,
 * which is why this branch does not implement {@link Priceable}.</p>
 */
public abstract class RoomStructure extends RoomObject implements Rotatable, Collidable {

    /** Default thickness a structure occupies along the wall (cm). */
    public static final double DEFAULT_THICKNESS = 10;
    /** Maximum distance (cm) from a wall for the structure to count as mounted on it. */
    public static final double WALL_TOLERANCE = 1.0;

    /**
     * Creates a structure with full state.
     *
     * @param id       unique identifier
     * @param name     display name
     * @param x        left edge (cm)
     * @param y        top edge (cm)
     * @param width    opening width along the wall (cm)
     * @param height   thickness (cm)
     * @param rotation clockwise rotation, a multiple of 90
     */
    protected RoomStructure(String id, String name, double x, double y, double width, double height, int rotation) {
        super(id, name, x, y, width, height, rotation);
    }

    /**
     * Creates an unrotated structure (mounted on the north wall) with a generated id.
     *
     * @param name   display name
     * @param x      left edge (cm)
     * @param y      top edge (cm)
     * @param width  opening width (cm)
     * @param height thickness (cm)
     */
    protected RoomStructure(String name, double x, double y, double width, double height) {
        super(name, x, y, width, height);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Rect getBoundsAfterRotation(int degrees) {
        return computeRotatedBounds(degrees);
    }

    /**
     * Returns the wall this structure belongs on (the side opposite its facing direction).
     *
     * @return the wall side
     */
    public Direction getWallSide() {
        return getFacing().opposite();
    }

    /**
     * Tells whether the structure actually touches the wall it belongs on.
     *
     * @param room the room containing the structure
     * @return {@code true} if within {@link #WALL_TOLERANCE} of its wall
     */
    public boolean isMountedOnWall(Room room) {
        return room.distanceToWall(getBounds(), getWallSide()) <= WALL_TOLERANCE;
    }
}
