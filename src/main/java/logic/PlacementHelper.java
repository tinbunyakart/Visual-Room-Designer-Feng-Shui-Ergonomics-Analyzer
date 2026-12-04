package logic;

import model.Direction;
import model.Rect;
import model.Room;
import util.GridSnapper;

/**
 * Geometry helpers for interactive placement: centering a new item on the cursor, keeping it inside
 * the walls, snapping it to the grid, and attaching doors and windows to the nearest wall.
 */
public final class PlacementHelper {

    /**
     * Where a wall-mounted structure should go.
     *
     * @param x        left edge of the footprint (cm)
     * @param y        top edge of the footprint (cm)
     * @param rotation rotation that makes the structure face into the room from {@code wall}
     * @param wall     the wall it is attached to
     */
    public record WallPlacement(double x, double y, int rotation, Direction wall) {
    }

    private PlacementHelper() {
    }

    /**
     * Builds a footprint of the given size centered on a point.
     *
     * @param width   footprint width (cm)
     * @param height  footprint height (cm)
     * @param centerX center x (cm)
     * @param centerY center y (cm)
     * @return the footprint
     */
    public static Rect centeredAt(double width, double height, double centerX, double centerY) {
        return new Rect(centerX - width / 2.0, centerY - height / 2.0, width, height);
    }

    /**
     * Shifts a footprint the minimum distance needed to bring it inside the room. A footprint
     * larger than the room is aligned to the top-left corner (and will still not fit).
     *
     * @param room   the room
     * @param bounds the footprint
     * @return the shifted footprint, same size
     */
    public static Rect clampInside(Room room, Rect bounds) {
        double x = clamp(bounds.x(), 0, room.getWidth() - bounds.width());
        double y = clamp(bounds.y(), 0, room.getHeight() - bounds.height());
        return new Rect(x, y, bounds.width(), bounds.height());
    }

    /**
     * Snaps the top-left corner of a footprint to the grid.
     *
     * @param bounds   the footprint
     * @param gridSize grid spacing in cm, positive
     * @return the snapped footprint, same size
     */
    public static Rect snapToGrid(Rect bounds, double gridSize) {
        return new Rect(GridSnapper.snap(bounds.x(), gridSize), GridSnapper.snap(bounds.y(), gridSize),
                bounds.width(), bounds.height());
    }

    /**
     * Computes where a door or window should go when the user points at {@code (pointX, pointY)}:
     * on the nearest wall, facing into the room, centered on the point along the wall and kept
     * within the wall's length.
     *
     * @param room      the room
     * @param width     the structure's opening width (cm)
     * @param thickness the structure's thickness (cm)
     * @param pointX    pointer x (cm)
     * @param pointY    pointer y (cm)
     * @return the placement
     */
    public static WallPlacement snapToWall(Room room, double width, double thickness, double pointX, double pointY) {
        double w = room.getWidth();
        double h = room.getHeight();
        Direction wall = nearestWall(room, pointX, pointY);
        double alongX = clamp(pointX - width / 2.0, 0, w - width);
        double alongY = clamp(pointY - width / 2.0, 0, h - width);
        return switch (wall) {
            case NORTH -> new WallPlacement(alongX, 0, 0, wall);
            case EAST -> new WallPlacement(w - thickness, alongY, 90, wall);
            case SOUTH -> new WallPlacement(alongX, h - thickness, 180, wall);
            case WEST -> new WallPlacement(0, alongY, 270, wall);
        };
    }

    /**
     * Finds the wall closest to a point.
     *
     * @param room   the room
     * @param pointX x (cm)
     * @param pointY y (cm)
     * @return the nearest wall; ties prefer NORTH, then SOUTH, WEST, EAST
     */
    public static Direction nearestWall(Room room, double pointX, double pointY) {
        double north = Math.abs(pointY);
        double south = Math.abs(room.getHeight() - pointY);
        double west = Math.abs(pointX);
        double east = Math.abs(room.getWidth() - pointX);
        double min = Math.min(Math.min(north, south), Math.min(west, east));
        if (min == north) {
            return Direction.NORTH;
        }
        if (min == south) {
            return Direction.SOUTH;
        }
        return min == west ? Direction.WEST : Direction.EAST;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(value, Math.max(min, max)));
    }
}
