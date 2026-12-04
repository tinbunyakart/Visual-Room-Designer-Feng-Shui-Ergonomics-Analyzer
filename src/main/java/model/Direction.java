package model;

/**
 * Compass direction on the top-down floor plan. {@link #NORTH} is the top of the screen
 * (decreasing y) and {@link #EAST} is the right (increasing x). Constants are declared in
 * clockwise order, which {@link #rotateClockwise(int)} relies on.
 */
public enum Direction {
    /** Toward the top wall ({@code y = 0}). */
    NORTH,
    /** Toward the right wall ({@code x = room width}). */
    EAST,
    /** Toward the bottom wall ({@code y = room height}). */
    SOUTH,
    /** Toward the left wall ({@code x = 0}). */
    WEST;

    /** Number of compass directions; used for modular rotation arithmetic. */
    private static final int COUNT = 4;

    /**
     * Returns the direction reached after turning clockwise the given number of quarter turns.
     *
     * @param quarterTurns number of 90-degree clockwise turns (negative turns counter-clockwise)
     * @return the resulting direction
     */
    public Direction rotateClockwise(int quarterTurns) {
        return values()[Math.floorMod(ordinal() + quarterTurns, COUNT)];
    }

    /**
     * Returns the opposite direction.
     *
     * @return the direction rotated by 180 degrees
     */
    public Direction opposite() {
        return rotateClockwise(2);
    }

    /**
     * Tells whether this direction points along the y axis.
     *
     * @return {@code true} for {@link #NORTH} and {@link #SOUTH}
     */
    public boolean isVertical() {
        return this == NORTH || this == SOUTH;
    }

    /**
     * Builds the strip of the given depth that lies directly beyond {@code origin}'s edge in this
     * direction and spans the same width as that edge. Used for clearance zones (for example,
     * the space in front of a wardrobe) and door-swing areas.
     *
     * @param origin the rectangle whose edge the zone is attached to
     * @param depth  how far the zone extends away from the edge (cm), not negative
     * @return the adjacent zone
     */
    public Rect adjacentZone(Rect origin, double depth) {
        return switch (this) {
            case NORTH -> new Rect(origin.x(), origin.y() - depth, origin.width(), depth);
            case SOUTH -> new Rect(origin.x(), origin.bottom(), origin.width(), depth);
            case EAST -> new Rect(origin.right(), origin.y(), depth, origin.height());
            case WEST -> new Rect(origin.x() - depth, origin.y(), depth, origin.height());
        };
    }

    /**
     * Tests whether {@code target} lies entirely beyond {@code origin} in this direction while
     * still being in line with it (their projections on the perpendicular axis overlap).
     * For example, a door is "ahead" of a bed's foot when it is past the foot edge and the
     * bed's width range overlaps the door's width range.
     *
     * @param origin the reference rectangle
     * @param target the rectangle to test
     * @return {@code true} if {@code target} is ahead of and aligned with {@code origin}
     */
    public boolean isAhead(Rect origin, Rect target) {
        return switch (this) {
            case NORTH -> target.bottom() <= origin.y() + Rect.EPSILON && origin.overlapsHorizontally(target);
            case SOUTH -> target.y() >= origin.bottom() - Rect.EPSILON && origin.overlapsHorizontally(target);
            case EAST -> target.x() >= origin.right() - Rect.EPSILON && origin.overlapsVertically(target);
            case WEST -> target.right() <= origin.x() + Rect.EPSILON && origin.overlapsVertically(target);
        };
    }
}
