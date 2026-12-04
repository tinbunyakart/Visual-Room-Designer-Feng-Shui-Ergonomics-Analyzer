package model;

/**
 * A sofa seating several people; its front side needs leg room.
 */
public class Sofa extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Sofa";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 200;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 90;
    /** Default price. */
    public static final double DEFAULT_PRICE = 12000;
    /** Default number of seats. */
    public static final int DEFAULT_SEAT_COUNT = 3;
    /** Ergonomic leg room needed in front of the seats (cm). */
    public static final double LEG_ROOM = 60;

    private final int seatCount;

    /**
     * Creates a sofa with full state.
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
    public Sofa(String id, String name, double x, double y, double width, double height, int rotation,
                double price, int seatCount) {
        super(id, name, x, y, width, height, rotation, price);
        if (seatCount < 1) {
            throw new IllegalArgumentException("seatCount must be at least 1: " + seatCount);
        }
        this.seatCount = seatCount;
    }

    /**
     * Creates a default-sized, unrotated three-seat sofa at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Sofa(double x, double y) {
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
     * Returns the leg room needed in front of the seats.
     *
     * @return {@link #LEG_ROOM}
     */
    @Override
    public double getRequiredFrontClearance() {
        return LEG_ROOM;
    }
}
