package model;

/**
 * Capability of an object that occupies floor space and can therefore collide with others.
 */
public interface Collidable {

    /**
     * Returns the axis-aligned footprint the object currently occupies.
     *
     * @return the bounds in room coordinates (cm)
     */
    Rect getBounds();

    /**
     * Tests whether this object's footprint overlaps another's (touching edges do not count).
     *
     * @param other the other collidable object
     * @return {@code true} if the footprints overlap
     */
    default boolean collidesWith(Collidable other) {
        return getBounds().intersects(other.getBounds());
    }
}
