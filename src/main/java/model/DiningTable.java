package model;

/**
 * A larger multi-purpose table for meals or group work. Chairs may be tucked under it, and its
 * front side needs room to pull a chair out and sit.
 */
public class DiningTable extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Dining Table";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 140;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 80;
    /** Default price. */
    public static final double DEFAULT_PRICE = 6500;
    /** Default number of seats around the table. */
    public static final int DEFAULT_SEAT_COUNT = 4;
    /** Ergonomic space needed to pull out a chair and sit (cm). */
    public static final double SEATING_CLEARANCE = 75;

    private final int seatCount;

    /**
     * Creates a dining table with full state.
     *
     * @param id        unique identifier
     * @param name      display name
     * @param x         left edge (cm)
     * @param y         top edge (cm)
     * @param width     width (cm)
     * @param height    depth (cm)
     * @param rotation  clockwise rotation, a multiple of 90
     * @param price     purchase price
     * @param seatCount number of seats, at least 1
     * @throws IllegalArgumentException if {@code seatCount} is less than 1
     */
    public DiningTable(String id, String name, double x, double y, double width, double height, int rotation,
                       double price, int seatCount) {
        super(id, name, x, y, width, height, rotation, price);
        if (seatCount < 1) {
            throw new IllegalArgumentException("seatCount must be at least 1: " + seatCount);
        }
        this.seatCount = seatCount;
    }

    /**
     * Creates a default-sized, unrotated four-seat dining table at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public DiningTable(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_PRICE);
        this.seatCount = DEFAULT_SEAT_COUNT;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Returns the number of seats.
     *
     * @return the seat count
     */
    public int getSeatCount() {
        return seatCount;
    }

    /**
     * Chairs may be tucked under a dining table.
     *
     * @return always {@code true}
     */
    @Override
    public boolean canTuckChairUnder() {
        return true;
    }

    /**
     * Returns the seating space needed in front of the table.
     *
     * @return {@link #SEATING_CLEARANCE}
     */
    @Override
    public double getRequiredFrontClearance() {
        return SEATING_CLEARANCE;
    }
}
