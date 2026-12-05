package model;

/**
 * Immutable axis-aligned rectangle measured in centimeters, used for footprints, clearance
 * zones and collision checks. The coordinate system has its origin at the room's top-left
 * (north-west) corner, with x growing east and y growing south.
 *
 * <p>This is a pure Java value type so the model never depends on JavaFX geometry classes.</p>
 *
 * @param x      left edge (cm)
 * @param y      top edge (cm)
 * @param width  horizontal size (cm), never negative
 * @param height vertical size (cm), never negative
 */
public record Rect(double x, double y, double width, double height) {

    /** Tolerance (cm) used to absorb floating-point error in containment and gap checks. */
    public static final double EPSILON = 1e-6;

    /**
     * Validates the rectangle components.
     *
     * @throws IllegalArgumentException if any value is not finite or a size is negative
     */
    public Rect {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(width) || !Double.isFinite(height)) {
            throw new IllegalArgumentException("Rect values must be finite numbers");
        }
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("Rect size must not be negative: " + width + " x " + height);
        }
    }

    /**
     * Returns the right edge.
     *
     * @return {@code x + width}
     */
    public double right() {
        return x + width;
    }

    /**
     * Returns the bottom edge.
     *
     * @return {@code y + height}
     */
    public double bottom() {
        return y + height;
    }

    /**
     * Returns the horizontal center.
     *
     * @return the x coordinate of the center
     */
    public double centerX() {
        return x + width / 2.0;
    }

    /**
     * Returns the vertical center.
     *
     * @return the y coordinate of the center
     */
    public double centerY() {
        return y + height / 2.0;
    }

    /**
     * Tests whether this rectangle and {@code other} share a region of positive area.
     * Rectangles that only touch along an edge do <em>not</em> intersect, so furniture may be
     * placed flush against other furniture.
     *
     * @param other the rectangle to test against
     * @return {@code true} if the interiors overlap
     */
    public boolean intersects(Rect other) {
        return overlapsHorizontally(other) && overlapsVertically(other);
    }

    /**
     * Tests whether {@code other} lies completely inside this rectangle (edges may touch).
     *
     * @param other the rectangle to test
     * @return {@code true} if {@code other} is fully contained
     */
    public boolean contains(Rect other) {
        return other.x >= x - EPSILON
                && other.y >= y - EPSILON
                && other.right() <= right() + EPSILON
                && other.bottom() <= bottom() + EPSILON;
    }

    /**
     * Tests whether the x-ranges of the two rectangles overlap by a positive length.
     *
     * @param other the rectangle to test against
     * @return {@code true} if the projections on the x axis overlap
     */
    public boolean overlapsHorizontally(Rect other) {
        return x < other.right() - EPSILON && other.x < right() - EPSILON;
    }

    /**
     * Tests whether the y-ranges of the two rectangles overlap by a positive length.
     *
     * @param other the rectangle to test against
     * @return {@code true} if the projections on the y axis overlap
     */
    public boolean overlapsVertically(Rect other) {
        return y < other.bottom() - EPSILON && other.y < bottom() - EPSILON;
    }

    /**
     * Returns the empty horizontal space between the two rectangles (0 if their x-ranges touch or overlap).
     *
     * @param other the other rectangle
     * @return the horizontal gap in cm
     */
    public double horizontalGap(Rect other) {
        return Math.max(0.0, Math.max(other.x - right(), x - other.right()));
    }

    /**
     * Returns the empty vertical space between the two rectangles (0 if their y-ranges touch or overlap).
     *
     * @param other the other rectangle
     * @return the vertical gap in cm
     */
    public double verticalGap(Rect other) {
        return Math.max(0.0, Math.max(other.y - bottom(), y - other.bottom()));
    }

    /**
     * Returns the shortest straight-line distance between the two rectangles' edges
     * (0 if they touch or overlap).
     *
     * @param other the other rectangle
     * @return the edge-to-edge distance in cm
     */
    public double distanceTo(Rect other) {
        return Math.hypot(horizontalGap(other), verticalGap(other));
    }
}
