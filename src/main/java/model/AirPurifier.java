package model;

/**
 * An indoor air purifier. It filters the air in a circle of radius {@code coverageRadiusCm}
 * around itself and draws air in through side intakes, so it needs at least
 * {@link #MIN_INTAKE_CLEARANCE} of free space from walls and other furniture.
 */
public class AirPurifier extends Furniture {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Air Purifier";
    /** Default width (cm). */
    public static final double DEFAULT_WIDTH = 35;
    /** Default depth (cm). */
    public static final double DEFAULT_HEIGHT = 35;
    /** Default price. */
    public static final double DEFAULT_PRICE = 4500;
    /** Default filtration coverage radius measured from the purifier center (cm). */
    public static final double DEFAULT_COVERAGE_RADIUS = 250;
    /** Minimum free space needed around the purifier for its air intakes (cm). */
    public static final double MIN_INTAKE_CLEARANCE = 20;

    private final double coverageRadiusCm;

    /**
     * Creates an air purifier with full state.
     *
     * @param id               unique identifier
     * @param name             display name
     * @param x                left edge (cm)
     * @param y                top edge (cm)
     * @param width            width (cm)
     * @param height           depth (cm)
     * @param rotation         clockwise rotation, a multiple of 90
     * @param price            purchase price
     * @param coverageRadiusCm filtration radius from the purifier center (cm), positive
     * @throws IllegalArgumentException if {@code coverageRadiusCm} is not positive
     */
    public AirPurifier(String id, String name, double x, double y, double width, double height, int rotation,
                       double price, double coverageRadiusCm) {
        super(id, name, x, y, width, height, rotation, price);
        if (!Double.isFinite(coverageRadiusCm) || coverageRadiusCm <= 0) {
            throw new IllegalArgumentException("coverageRadiusCm must be a positive number: " + coverageRadiusCm);
        }
        this.coverageRadiusCm = coverageRadiusCm;
    }

    /**
     * Creates a default-sized air purifier at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public AirPurifier(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_PRICE);
        this.coverageRadiusCm = DEFAULT_COVERAGE_RADIUS;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Returns the filtration coverage radius, measured from the purifier center.
     *
     * @return the radius in cm
     */
    public double getCoverageRadiusCm() {
        return coverageRadiusCm;
    }

    /**
     * Returns the floor area the purifier is designed to clean, {@code pi * r^2}.
     *
     * @return the coverage area in cm²
     */
    public double getCoverageArea() {
        return Math.PI * coverageRadiusCm * coverageRadiusCm;
    }

    /**
     * Returns the zone that must stay free for the air intakes: the footprint grown by
     * {@link #MIN_INTAKE_CLEARANCE} on every side.
     *
     * @return the intake zone in room coordinates
     */
    public Rect getIntakeZone() {
        Rect b = getBounds();
        return new Rect(b.x() - MIN_INTAKE_CLEARANCE, b.y() - MIN_INTAKE_CLEARANCE,
                b.width() + 2 * MIN_INTAKE_CLEARANCE, b.height() + 2 * MIN_INTAKE_CLEARANCE);
    }
}
