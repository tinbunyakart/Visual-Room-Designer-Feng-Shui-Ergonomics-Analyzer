package util;

/**
 * Snaps coordinates to a square grid so objects line up neatly on the floor plan.
 */
public final class GridSnapper {

    /** Default grid spacing in centimeters. */
    public static final double DEFAULT_GRID_SIZE = 10.0;

    private GridSnapper() {
    }

    /**
     * Rounds a value to the nearest multiple of the grid size.
     *
     * @param value    the value in cm
     * @param gridSize the grid spacing in cm, positive
     * @return the snapped value
     * @throws IllegalArgumentException if {@code gridSize} is not positive
     */
    public static double snap(double value, double gridSize) {
        if (!Double.isFinite(gridSize) || gridSize <= 0) {
            throw new IllegalArgumentException("gridSize must be positive: " + gridSize);
        }
        return Math.round(value / gridSize) * gridSize;
    }

    /**
     * Rounds a value to the nearest multiple of {@link #DEFAULT_GRID_SIZE}.
     *
     * @param value the value in cm
     * @return the snapped value
     */
    public static double snap(double value) {
        return snap(value, DEFAULT_GRID_SIZE);
    }
}
