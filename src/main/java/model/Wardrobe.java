package model;

/**
 * A wardrobe whose hinged doors are on its front side and need room to swing open.
 */
public class Wardrobe extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Wardrobe";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 100;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 60;
    /** Default price. */
    public static final double DEFAULT_PRICE = 5000;
    /** Default space needed for the wardrobe doors to open (cm). */
    public static final double DEFAULT_DOOR_CLEARANCE = 60;

    private final double doorClearance;

    /**
     * Creates a wardrobe with full state.
     *
     * @param id            unique identifier
     * @param name          display name
     * @param x             left edge (cm)
     * @param y             top edge (cm)
     * @param width         width (cm)
     * @param height        depth (cm)
     * @param rotation      clockwise rotation, a multiple of 90
     * @param price         purchase price
     * @param doorClearance space needed in front to open the doors (cm), positive
     * @throws IllegalArgumentException if {@code doorClearance} is not positive
     */
    public Wardrobe(String id, String name, double x, double y, double width, double height, int rotation,
                    double price, double doorClearance) {
        super(id, name, x, y, width, height, rotation, price);
        this.doorClearance = requirePositiveClearance(doorClearance);
    }

    /**
     * Creates a default-sized, unrotated wardrobe at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Wardrobe(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_PRICE);
        this.doorClearance = DEFAULT_DOOR_CLEARANCE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Returns the space needed in front for the doors to open.
     *
     * @return the door clearance in cm
     */
    public double getDoorClearance() {
        return doorClearance;
    }

    /**
     * Returns the door clearance as the required front clearance.
     *
     * @return {@link #getDoorClearance()}
     */
    @Override
    public double getRequiredFrontClearance() {
        return doorClearance;
    }

    private static double requirePositiveClearance(double value) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException("doorClearance must be positive: " + value);
        }
        return value;
    }
}
