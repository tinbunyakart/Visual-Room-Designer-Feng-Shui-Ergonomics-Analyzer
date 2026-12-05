package model;

/**
 * A standing floor lamp that lights a circle of radius {@code lightRadiusCm} around its center.
 * It is a {@link LightSource}, so a desk inside that circle counts as properly lit even when no
 * window is close enough. The lamp is light and round, so walkway checks treat it as easily movable.
 */
public class FloorLamp extends Furniture implements LightSource {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Floor Lamp";
    /** Default width of the base (cm). */
    public static final double DEFAULT_WIDTH = 40;
    /** Default depth of the base (cm). */
    public static final double DEFAULT_HEIGHT = 40;
    /** Default price. */
    public static final double DEFAULT_PRICE = 1500;
    /** Default radius of useful illumination around the lamp (cm). */
    public static final double DEFAULT_LIGHT_RADIUS = 150;

    private final double lightRadiusCm;

    /**
     * Creates a floor lamp with full state.
     *
     * @param id            unique identifier
     * @param name          display name
     * @param x             left edge (cm)
     * @param y             top edge (cm)
     * @param width         base width (cm)
     * @param height        base depth (cm)
     * @param rotation      clockwise rotation, a multiple of 90
     * @param price         purchase price
     * @param lightRadiusCm illumination radius measured from the lamp center (cm), positive
     * @throws IllegalArgumentException if {@code lightRadiusCm} is not positive
     */
    public FloorLamp(String id, String name, double x, double y, double width, double height, int rotation,
                     double price, double lightRadiusCm) {
        super(id, name, x, y, width, height, rotation, price);
        this.lightRadiusCm = requirePositiveRadius(lightRadiusCm);
    }

    /**
     * Creates a default-sized floor lamp at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public FloorLamp(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_PRICE);
        this.lightRadiusCm = DEFAULT_LIGHT_RADIUS;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Returns the illumination radius, measured from the lamp center.
     *
     * @return the radius in cm
     */
    public double getLightRadiusCm() {
        return lightRadiusCm;
    }

    /**
     * A lamp lights {@code target} if the closest point of the target is within the light radius
     * of the lamp center.
     *
     * @param target the footprint to test
     * @return {@code true} if any part of {@code target} is within {@link #getLightRadiusCm()}
     */
    @Override
    public boolean illuminates(Rect target) {
        Rect b = getBounds();
        double cx = b.centerX();
        double cy = b.centerY();
        double dx = Math.max(0.0, Math.max(target.x() - cx, cx - target.right()));
        double dy = Math.max(0.0, Math.max(target.y() - cy, cy - target.bottom()));
        return Math.hypot(dx, dy) <= lightRadiusCm + Rect.EPSILON;
    }

    /**
     * A lamp gives artificial light.
     *
     * @return always {@code false}
     */
    @Override
    public boolean isNaturalLight() {
        return false;
    }

    /**
     * A floor lamp is light and easily moved.
     *
     * @return always {@code true}
     */
    @Override
    public boolean isEasilyMovable() {
        return true;
    }

    private static double requirePositiveRadius(double radius) {
        if (!Double.isFinite(radius) || radius <= 0) {
            throw new IllegalArgumentException("lightRadiusCm must be a positive number: " + radius);
        }
        return radius;
    }
}
