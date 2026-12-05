package logic;

import java.util.ArrayList;
import java.util.List;

import model.Rect;
import model.Room;
import model.RoomObject;

/**
 * Detects overlapping objects and placements outside the room's walls.
 *
 * <p>Two objects collide when their footprints overlap by a positive area and neither
 * {@link RoomObject#canOverlap(RoomObject) allows} the overlap (a chair may be tucked under a
 * desk, furniture may stand under a window, anything may stand on a {@link model.Rug}). Because
 * a rug allows overlaps, it never produces a false collision warning, yet {@link #findOutOfBounds(Room)}
 * still reports it if it extends past the walls. The class is stateless.</p>
 */
public final class CollisionDetector {

    /**
     * A pair of objects whose footprints overlap.
     *
     * @param first  the object placed earlier
     * @param second the object placed later
     */
    public record Collision(RoomObject first, RoomObject second) {
    }

    private CollisionDetector() {
    }

    /**
     * Tells whether two objects are allowed to share floor space.
     *
     * @param a one object
     * @param b another object
     * @return {@code true} if either object permits overlapping the other
     */
    public static boolean mayOverlap(RoomObject a, RoomObject b) {
        return a.canOverlap(b) || b.canOverlap(a);
    }

    /**
     * Tests whether a footprint fits inside the room.
     *
     * @param room   the room
     * @param bounds the footprint
     * @return {@code true} if it is completely inside the walls
     */
    public static boolean isWithinRoom(Room room, Rect bounds) {
        return room.isInside(bounds);
    }

    /**
     * Finds the objects that a subject would collide with if it occupied {@code proposedBounds}.
     * The subject itself is ignored, so this can test a move or rotation before applying it.
     *
     * @param room           the room
     * @param subject        the object being placed or moved
     * @param proposedBounds the footprint to test
     * @return the colliding objects in placement order
     */
    public static List<RoomObject> findCollisions(Room room, RoomObject subject, Rect proposedBounds) {
        List<RoomObject> result = new ArrayList<>();
        for (RoomObject other : room.getObjects()) {
            if (!other.getId().equals(subject.getId())
                    && !mayOverlap(subject, other)
                    && proposedBounds.intersects(other.getBounds())) {
                result.add(other);
            }
        }
        return result;
    }

    /**
     * Tests whether a subject can occupy {@code proposedBounds}: inside the room and not colliding.
     *
     * @param room           the room
     * @param subject        the object being placed or moved
     * @param proposedBounds the footprint to test
     * @return {@code true} if the placement is free and inside the walls
     */
    public static boolean canPlace(Room room, RoomObject subject, Rect proposedBounds) {
        return isWithinRoom(room, proposedBounds) && findCollisions(room, subject, proposedBounds).isEmpty();
    }

    /**
     * Finds every colliding pair in the room. Each pair is reported once.
     *
     * @param room the room
     * @return the collisions found
     */
    public static List<Collision> findAllCollisions(Room room) {
        List<RoomObject> objects = room.getObjects();
        List<Collision> result = new ArrayList<>();
        for (int i = 0; i < objects.size(); i++) {
            for (int j = i + 1; j < objects.size(); j++) {
                RoomObject a = objects.get(i);
                RoomObject b = objects.get(j);
                if (!mayOverlap(a, b) && a.getBounds().intersects(b.getBounds())) {
                    result.add(new Collision(a, b));
                }
            }
        }
        return result;
    }

    /**
     * Finds objects whose footprint extends outside the room.
     *
     * @param room the room
     * @return the out-of-bounds objects
     */
    public static List<RoomObject> findOutOfBounds(Room room) {
        return room.getObjects().stream().filter(o -> !room.isInside(o.getBounds())).toList();
    }
}
