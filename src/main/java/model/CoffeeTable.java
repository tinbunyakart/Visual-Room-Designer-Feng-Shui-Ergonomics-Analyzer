package model;

/**
 * A low table placed in front of a sofa. Its tabletop is either rectangular or rounded (oval);
 * the shape only affects how it is drawn, its footprint is always the bounding rectangle.
 */
public class CoffeeTable extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Coffee Table";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 100;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 60;
    /** Default price. */
    public static final double DEFAULT_PRICE = 2200;

    private final boolean rounded;

    /**
     * Creates a coffee table with full state.
     *
     * @param id       unique identifier
     * @param name     display name
     * @param x        left edge (cm)
     * @param y        top edge (cm)
     * @param width    width (cm)
     * @param height   depth (cm)
     * @param rotation clockwise rotation, a multiple of 90
     * @param price    purchase price
     * @param rounded  {@code true} for a rounded (oval) tabletop, {@code false} for rectangular
     */
    public CoffeeTable(String id, String name, double x, double y, double width, double height, int rotation,
                       double price, boolean rounded) {
        super(id, name, x, y, width, height, rotation, price);
        this.rounded = rounded;
    }

    /**
     * Creates a default-sized, unrotated rectangular coffee table at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public CoffeeTable(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_PRICE);
        this.rounded = false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Tells whether the tabletop is rounded.
     *
     * @return {@code true} for an oval tabletop
     */
    public boolean isRounded() {
        return rounded;
    }
}
