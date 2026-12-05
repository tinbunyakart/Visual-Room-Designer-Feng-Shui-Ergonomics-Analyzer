package logic;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import model.Furniture;
import model.Rect;
import model.Room;

/**
 * Floor-area statistics shown in the status bar.
 *
 * <p>The covered area is the exact union of furniture footprints (overlaps counted once), clipped
 * to the room, computed with coordinate compression.</p>
 */
public final class RoomMetrics {

    /** Square centimeters per square meter. */
    public static final double CM2_PER_M2 = 10_000.0;

    private RoomMetrics() {
    }

    /**
     * Returns the total floor area.
     *
     * @param room the room
     * @return area in cm²
     */
    public static double floorArea(Room room) {
        return room.getWidth() * room.getHeight();
    }

    /**
     * Returns the floor area covered by furniture. Doors, windows and walkable floor coverings such
     * as rugs do not count, because the floor under them is still usable.
     *
     * @param room the room
     * @return area in cm²
     */
    public static double coveredArea(Room room) {
        List<Rect> clipped = new ArrayList<>();
        Rect floor = room.getBounds();
        for (Furniture f : room.getFurniture()) {
            if (f.isFloorCovering()) {
                continue;
            }
            Rect b = f.getBounds();
            double x1 = Math.max(b.x(), floor.x());
            double y1 = Math.max(b.y(), floor.y());
            double x2 = Math.min(b.right(), floor.right());
            double y2 = Math.min(b.bottom(), floor.bottom());
            if (x2 > x1 && y2 > y1) {
                clipped.add(new Rect(x1, y1, x2 - x1, y2 - y1));
            }
        }
        return unionArea(clipped);
    }

    /**
     * Returns the free floor area.
     *
     * @param room the room
     * @return area in cm²
     */
    public static double usableArea(Room room) {
        return floorArea(room) - coveredArea(room);
    }

    /**
     * Returns the free floor area as a fraction of the total.
     *
     * @param room the room
     * @return a value in {@code [0, 1]}
     */
    public static double usableRatio(Room room) {
        return usableArea(room) / floorArea(room);
    }

    /**
     * Computes the area of the union of rectangles, counting overlapping regions once.
     *
     * @param rects the rectangles
     * @return the union area
     */
    public static double unionArea(List<Rect> rects) {
        TreeSet<Double> xs = new TreeSet<>();
        TreeSet<Double> ys = new TreeSet<>();
        for (Rect r : rects) {
            xs.add(r.x());
            xs.add(r.right());
            ys.add(r.y());
            ys.add(r.bottom());
        }
        Double[] xa = xs.toArray(new Double[0]);
        Double[] ya = ys.toArray(new Double[0]);
        double total = 0;
        for (int i = 0; i + 1 < xa.length; i++) {
            for (int j = 0; j + 1 < ya.length; j++) {
                double mx = (xa[i] + xa[i + 1]) / 2.0;
                double my = (ya[j] + ya[j + 1]) / 2.0;
                for (Rect r : rects) {
                    if (mx > r.x() && mx < r.right() && my > r.y() && my < r.bottom()) {
                        total += (xa[i + 1] - xa[i]) * (ya[j + 1] - ya[j]);
                        break;
                    }
                }
            }
        }
        return total;
    }
}
