package model;

/**
 * A compact bedside table. At rotation 0 its drawers face south, so the front side needs a little
 * space for the drawers to slide out.
 */
public class Nightstand extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Nightstand";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 45;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 40;
    /** Default price. */
    public static final double DEFAULT_PRICE = 1200;
    /** Default number of drawers. */
    public static final int DEFAULT_DRAWER_COUNT = 2;
    /** Space needed in front to pull the drawers out (cm). */
    public static final double DRAWER_CLEARANCE = 35;

    private final int drawerCount;

    /**
     * Creates a nightstand with full state.
     *
     * @param id          unique identifier
     * @param name        display name
     * @param x           left edge (cm)
     * @param y           top edge (cm)
     * @param width       width (cm)
     * @param height      depth (cm)
     * @param rotation    clockwise rotation, a multiple of 90
     * @param price       purchase price
     * @param drawerCount number of drawers, at least 0
     * @throws IllegalArgumentException if {@code drawerCount} is negative
     */
    public Nightstand(String id, String name, double x, double y, double width, double height, int rotation,
                      double price, int drawerCount) {
        super(id, name, x, y, width, height, rotation, price);
        if (drawerCount < 0) {
            throw new IllegalArgumentException("drawerCount must not be negative: " + drawerCount);
        }
        this.drawerCount = drawerCount;
    }

    /**
     * Creates a default-sized, unrotated two-drawer nightstand at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Nightstand(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_PRICE);
        this.drawerCount = DEFAULT_DRAWER_COUNT;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Returns the number of drawers.
     *
     * @return the drawer count
     */
    public int getDrawerCount() {
        return drawerCount;
    }

    /**
     * Returns the side the drawers open toward.
     *
     * @return the facing direction
     */
    public Direction getDrawerDirection() {
        return getFacing();
    }

    /**
     * Returns the drawer pull-out space, or 0 for a nightstand without drawers.
     *
     * @return {@link #DRAWER_CLEARANCE} or 0
     */
    @Override
    public double getRequiredFrontClearance() {
        return drawerCount > 0 ? DRAWER_CLEARANCE : 0.0;
    }
}
