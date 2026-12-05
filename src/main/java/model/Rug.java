package model;

/**
 * A floor carpet. A rug lies flat on the floor, so other furniture may stand on top of it and
 * people can walk across it: it never causes a collision with furniture, doors or windows, it is
 * not an obstacle for walkway or door-swing checks, and it does not reduce the usable floor area.
 * It must still fit inside the room and its price still counts toward the budget.
 *
 * <p>Two rugs on top of each other are reported as a collision so stacked rugs are not hidden.</p>
 */
public class Rug extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Rug";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 200;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 140;
    /** Default price. */
    public static final double DEFAULT_PRICE = 2500;

    /**
     * Creates a rug with full state.
     *
     * @param id       unique identifier
     * @param name     display name
     * @param x        left edge (cm)
     * @param y        top edge (cm)
     * @param width    width (cm)
     * @param height   depth (cm)
     * @param rotation clockwise rotation, a multiple of 90
     * @param price    purchase price
     */
    public Rug(String id, String name, double x, double y, double width, double height, int rotation,
               double price) {
        super(id, name, x, y, width, height, rotation, price);
    }

    /**
     * Creates a default-sized, unrotated rug at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Rug(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_PRICE);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Anything except another rug may share floor space with a rug.
     *
     * @param other the other object
     * @return {@code false} only if {@code other} is also a rug
     */
    @Override
    public boolean canOverlap(RoomObject other) {
        return !(other instanceof Rug);
    }

    /**
     * A rug is a walkable floor covering.
     *
     * @return always {@code true}
     */
    @Override
    public boolean isFloorCovering() {
        return true;
    }
}
