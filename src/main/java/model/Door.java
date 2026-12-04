package model;

import java.util.Optional;

/**
 * A hinged door. An inward-opening door sweeps a square area (side = door width) into the room
 * that must stay free of furniture.
 */
public class Door extends RoomStructure {

    /** Type discriminator and display label. */
    public static final String TYPE_NAME = "Door";
    /** Default door leaf width (cm). */
    public static final double DEFAULT_WIDTH = 90;

    private final boolean inwardOpening;

    /**
     * Creates a door with full state.
     *
     * @param id          unique identifier
     * @param name        display name
     * @param x           left edge (cm)
     * @param y           top edge (cm)
     * @param width       door leaf width (cm)
     * @param height      wall thickness (cm)
     * @param rotation    clockwise rotation, a multiple of 90
     * @param inwardOpening {@code true} if the door swings into this room
     */
    public Door(String id, String name, double x, double y, double width, double height, int rotation,
                boolean inwardOpening) {
        super(id, name, x, y, width, height, rotation);
        this.inwardOpening = inwardOpening;
    }

    /**
     * Creates a default, inward-opening door on the north wall at the given position.
     *
     * @param x left edge (cm)
     * @param y top edge (cm)
     */
    public Door(double x, double y) {
        super(TYPE_NAME, x, y, DEFAULT_WIDTH, DEFAULT_THICKNESS);
        this.inwardOpening = true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * Tells whether the door swings into this room.
     *
     * @return {@code true} if it opens inward
     */
    public boolean isInwardOpening() {
        return inwardOpening;
    }

    /**
     * Returns the area swept by the door leaf inside the room: a square with side equal to the
     * door width, directly in front of the door.
     *
     * @return the swing area, or empty if the door opens outward
     */
    public Optional<Rect> getSwingArea() {
        if (!inwardOpening) {
            return Optional.empty();
        }
        return Optional.of(getFacing().adjacentZone(getBounds(), getWidth()));
    }
}
