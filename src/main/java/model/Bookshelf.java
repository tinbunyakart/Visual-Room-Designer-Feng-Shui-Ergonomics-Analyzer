package model;

/**
 * A shelving unit. At rotation 0 its open front faces south; that side needs room to stand and
 * reach the books.
 */
public class Bookshelf extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Bookshelf";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 80;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 30;
    /** Default price. */
    public static final double DEFAULT_PRICE = 2500;
    /** Default number of shelves. */
    public static final int DEFAULT_SHELF_COUNT = 5;
    /** Space needed in front to browse the shelves (cm). */
    public static final double ACCESS_CLEARANCE = 50;

    private final int shelfCount;

    /**
     * Creates a bookshelf with full state.
     *
     * @param id         unique identifier
     * @param name       display name
     * @param x          left edge (cm)
     * @param y          top edge (cm)
     * @param width      width (cm)
     * @param height     depth (cm)
     * @param rotation   clockwise rotation, a multiple of 90
     * @param price      purchase price
     * @param shelfCount number of shelves, at least 1
     * @throws IllegalArgumentException if {@code shelfCount} is less than 1
     */
    public Bookshelf(String id, String name, double x, double y, double width, double height, int rotation,
                     double price, int shelfCount) {
        super(id, name, x, y, width, height, rotation, price);
        if (shelfCount < 1) {
            throw new IllegalArgumentException("shelfCount must be at least 1: " + shelfCount);
        }
        this.shelfCount = shelfCount;
    }

    /**
     * Creates a default-sized, unrotated five-shelf bookshelf at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Bookshelf(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_PRICE);
        this.shelfCount = DEFAULT_SHELF_COUNT;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Returns the number of shelves.
     *
     * @return the shelf count
     */
    public int getShelfCount() {
        return shelfCount;
    }

    /**
     * Returns the space needed in front to reach the books.
     *
     * @return {@link #ACCESS_CLEARANCE}
     */
    @Override
    public double getRequiredFrontClearance() {
        return ACCESS_CLEARANCE;
    }
}
