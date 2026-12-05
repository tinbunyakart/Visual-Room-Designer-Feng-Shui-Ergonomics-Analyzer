package model;

/**
 * Something that lights part of the room, such as a {@link Window} (daylight) or a
 * {@link FloorLamp} (artificial light).
 *
 * <p>The desk lighting rule asks every {@code LightSource} whether it illuminates a desk, without
 * knowing how each source spreads its light (a rectangular daylight zone for a window, a circle
 * for a lamp).</p>
 */
public interface LightSource {

    /**
     * Tests whether this source lights any part of {@code target}.
     *
     * @param target the footprint to test
     * @return {@code true} if the target receives useful light from this source
     */
    boolean illuminates(Rect target);

    /**
     * Tells whether this is natural daylight (as opposed to an electric lamp).
     *
     * @return {@code true} for daylight sources
     */
    boolean isNaturalLight();
}
