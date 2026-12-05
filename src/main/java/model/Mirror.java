package model;

/**
 * A full-length standing mirror. At rotation 0 the reflective glass faces south. The Feng Shui
 * analyzer checks that the glass does not face a bed.
 */
public class Mirror extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Mirror";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 50;
    /** Default depth of the stand (cm). */
    public static final double DEFAULT_HEIGHT = 30;
    /** Default price. */
    public static final double DEFAULT_PRICE = 1800;

    /**
     * Creates a mirror with full state.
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
    public Mirror(String id, String name, double x, double y, double width, double height, int rotation,
                  double price) {
        super(id, name, x, y, width, height, rotation, price);
    }

    /**
     * Creates a default-sized, unrotated mirror at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Mirror(double x, double y) {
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
     * Returns the direction the reflective glass faces.
     *
     * @return the facing direction
     */
    public Direction getReflectionDirection() {
        return getFacing();
    }

    /**
     * Tests whether {@code target} is directly in front of the glass: beyond the mirror's front
     * edge and in line with it.
     *
     * @param target the footprint to test
     * @return {@code true} if the mirror reflects {@code target}
     */
    public boolean reflects(Rect target) {
        return getReflectionDirection().isAhead(getBounds(), target);
    }
}
