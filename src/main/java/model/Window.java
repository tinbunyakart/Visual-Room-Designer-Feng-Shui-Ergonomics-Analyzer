package model;

/**
 * A window that provides natural light to a zone in front of it (a {@link LightSource}). Furniture may sit under a
 * window (their footprints may overlap), for example a desk placed against the window wall.
 */
public class Window extends RoomStructure implements LightSource {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Window";
    /** Default window width (cm). */
    public static final double DEFAULT_WIDTH = 120;
    /** How far useful daylight reaches into the room from the window (cm). */
    public static final double LIGHT_DEPTH = 250;
    /** How far daylight spreads sideways beyond each edge of the window (cm). */
    public static final double LIGHT_SPREAD = 50;

    /**
     * Creates a window with full state.
     *
     * @param id       unique identifier
     * @param name     display name
     * @param x        left edge (cm)
     * @param y        top edge (cm)
     * @param width    window width (cm)
     * @param height   wall thickness (cm)
     * @param rotation clockwise rotation, a multiple of 90
     */
    public Window(String id, String name, double x, double y, double width, double height, int rotation) {
        super(id, name, x, y, width, height, rotation);
    }

    /**
     * Creates a default window on the north wall at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Window(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_THICKNESS);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Furniture may stand under a window.
     *
     * @param other the other object
     * @return {@code true} if {@code other} is {@link Furniture}
     */
    @Override
    public boolean canOverlap(RoomObject other) {
        return other instanceof Furniture;
    }

    /**
     * Returns the zone that receives useful natural light: {@link #LIGHT_DEPTH} deep into the
     * room and widened by {@link #LIGHT_SPREAD} on both sides of the window.
     *
     * @return the lit zone
     */
    public Rect getLightZone() {
        Rect zone = getFacing().adjacentZone(getBounds(), LIGHT_DEPTH);
        if (getFacing().isVertical()) {
            return new Rect(zone.x() - LIGHT_SPREAD, zone.y(), zone.width() + 2 * LIGHT_SPREAD, zone.height());
        }
        return new Rect(zone.x(), zone.y() - LIGHT_SPREAD, zone.width(), zone.height() + 2 * LIGHT_SPREAD);
    }

    /**
     * A window lights everything that touches its {@link #getLightZone() light zone}.
     *
     * @param target the footprint to test
     * @return {@code true} if {@code target} intersects the light zone
     */
    @Override
    public boolean illuminates(Rect target) {
        return getLightZone().intersects(target);
    }

    /**
     * Windows provide daylight.
     *
     * @return always {@code true}
     */
    @Override
    public boolean isNaturalLight() {
        return true;
    }
}
