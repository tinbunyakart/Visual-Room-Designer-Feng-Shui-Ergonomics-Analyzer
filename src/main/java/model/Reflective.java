package model;

/**
 * Something with a reflective surface (a mirror pane) that faces one direction on the floor plan.
 *
 * <p>Feng Shui rules check every {@code Reflective} object through this interface instead of
 * testing for concrete classes, so a standing {@link Mirror} and the mirror built into a
 * {@link VanityTable} are evaluated by exactly the same code (polymorphism). A new reflective item
 * only has to implement this interface to be covered.</p>
 */
public interface Reflective {

    /**
     * Returns the direction the reflective surface faces.
     *
     * @return the reflection direction
     */
    Direction getReflectionDirection();

    /**
     * Returns the current footprint of the object that carries the reflective surface.
     * {@link RoomObject#getBounds()} already satisfies this method.
     *
     * @return the footprint in room coordinates
     */
    Rect getBounds();

    /**
     * Tests whether {@code target} lies directly in front of the reflective surface: beyond the
     * object's front edge in {@link #getReflectionDirection()} and in line with it.
     *
     * @param target the footprint to test
     * @return {@code true} if the surface reflects {@code target}
     */
    default boolean reflects(Rect target) {
        return getReflectionDirection().isAhead(getBounds(), target);
    }
}
