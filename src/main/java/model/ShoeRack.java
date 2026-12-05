package model;

/**
 * An entryway shoe rack with open tiers. At rotation 0 the open front faces south, and a person
 * needs {@link #ACCESS_CLEARANCE} of space in front to put shoes in and take them out. For
 * hygiene a shoe rack belongs near the door and away from the bed.
 */
public class ShoeRack extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Shoe Rack";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 80;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 30;
    /** Default price. */
    public static final double DEFAULT_PRICE = 900;
    /** Default number of tiers. */
    public static final int DEFAULT_TIER_COUNT = 3;
    /** Space needed in front to reach the shoes (cm). */
    public static final double ACCESS_CLEARANCE = 40;

    private final int tierCount;

    /**
     * Creates a shoe rack with full state.
     *
     * @param id        unique identifier
     * @param name      display name
     * @param x         left edge (cm)
     * @param y         top edge (cm)
     * @param width     width (cm)
     * @param height    depth (cm)
     * @param rotation  clockwise rotation, a multiple of 90
     * @param price     purchase price
     * @param tierCount number of shoe tiers, at least 1
     * @throws IllegalArgumentException if {@code tierCount} is less than 1
     */
    public ShoeRack(String id, String name, double x, double y, double width, double height, int rotation,
                    double price, int tierCount) {
        super(id, name, x, y, width, height, rotation, price);
        if (tierCount < 1) {
            throw new IllegalArgumentException("tierCount must be at least 1: " + tierCount);
        }
        this.tierCount = tierCount;
    }

    /**
     * Creates a default-sized three-tier shoe rack at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public ShoeRack(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_PRICE);
        this.tierCount = DEFAULT_TIER_COUNT;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Returns the number of shoe tiers.
     *
     * @return the tier count
     */
    public int getTierCount() {
        return tierCount;
    }

    /**
     * Returns the side the open front faces, from which shoes are reached.
     *
     * @return the access direction
     */
    public Direction getAccessDirection() {
        return getFacing();
    }

    /**
     * Returns the space needed in front of the rack.
     *
     * @return {@link #ACCESS_CLEARANCE}
     */
    @Override
    public double getRequiredFrontClearance() {
        return ACCESS_CLEARANCE;
    }
}
