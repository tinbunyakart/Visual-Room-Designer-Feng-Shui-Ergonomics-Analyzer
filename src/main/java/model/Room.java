package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A rectangular room (in cm) holding the objects placed on its floor plan and a furniture budget.
 *
 * <p>The room is the single gatekeeper for geometry changes. Every operation that adds, moves,
 * rotates or resizes an object first checks that the resulting footprint stays inside the walls.
 * An invalid change is rejected (the method returns {@code false}) and leaves the room
 * unchanged. Overlaps between objects are allowed here so the user can rearrange freely; they
 * are reported by the analyzer instead.</p>
 */
public class Room {

    private final double width;
    private final double height;
    private double budget;
    private final List<RoomObject> objects = new ArrayList<>();

    /**
     * Creates an empty room.
     *
     * @param width  interior width (cm), positive
     * @param height interior depth (cm), positive
     * @param budget furniture budget; 0 means "no budget set"
     * @throws IllegalArgumentException if a dimension is not positive or the budget is negative
     */
    public Room(double width, double height, double budget) {
        if (!Double.isFinite(width) || width <= 0 || !Double.isFinite(height) || height <= 0) {
            throw new IllegalArgumentException("Room dimensions must be positive: " + width + " x " + height);
        }
        this.width = width;
        this.height = height;
        setBudget(budget);
    }

    /**
     * Returns the interior width.
     *
     * @return width in cm
     */
    public double getWidth() {
        return width;
    }

    /**
     * Returns the interior depth.
     *
     * @return height in cm
     */
    public double getHeight() {
        return height;
    }

    /**
     * Returns the furniture budget.
     *
     * @return the budget; 0 means no budget is set
     */
    public double getBudget() {
        return budget;
    }

    /**
     * Sets the furniture budget.
     *
     * @param budget the new budget, not negative (0 disables the budget check)
     * @throws IllegalArgumentException if {@code budget} is negative or not finite
     */
    public final void setBudget(double budget) {
        if (!Double.isFinite(budget) || budget < 0) {
            throw new IllegalArgumentException("Budget must be a non-negative number: " + budget);
        }
        this.budget = budget;
    }

    /**
     * Returns the room's floor area as a rectangle anchored at the origin.
     *
     * @return {@code Rect(0, 0, width, height)}
     */
    public Rect getBounds() {
        return new Rect(0, 0, width, height);
    }

    /**
     * Tests whether a footprint lies completely inside the walls.
     *
     * @param bounds the footprint to test
     * @return {@code true} if it fits inside the room
     */
    public boolean isInside(Rect bounds) {
        return getBounds().contains(bounds);
    }

    /**
     * Returns the distance from a footprint's edge to the wall in the given direction.
     * The value is negative if the footprint pokes through that wall.
     *
     * @param bounds    the footprint
     * @param direction which wall to measure to
     * @return distance in cm
     */
    public double distanceToWall(Rect bounds, Direction direction) {
        return switch (direction) {
            case NORTH -> bounds.y();
            case SOUTH -> height - bounds.bottom();
            case WEST -> bounds.x();
            case EAST -> width - bounds.right();
        };
    }

    /**
     * Returns a read-only view of all objects in placement order (later objects are drawn on top).
     *
     * @return an unmodifiable list
     */
    public List<RoomObject> getObjects() {
        return Collections.unmodifiableList(objects);
    }

    /**
     * Returns all objects that are instances of the given type, in placement order.
     *
     * @param type the class or interface to filter by
     * @param <T>  the requested type
     * @return a new list of matching objects
     */
    public <T> List<T> getObjectsOfType(Class<T> type) {
        return objects.stream().filter(type::isInstance).map(type::cast).toList();
    }

    /**
     * Returns all furniture.
     *
     * @return a new list of furniture in placement order
     */
    public List<Furniture> getFurniture() {
        return getObjectsOfType(Furniture.class);
    }

    /**
     * Returns the number of objects in the room.
     *
     * @return the object count
     */
    public int getObjectCount() {
        return objects.size();
    }

    /**
     * Finds an object by id.
     *
     * @param id the object id
     * @return the object, or empty if no object has that id
     */
    public Optional<RoomObject> findById(String id) {
        return objects.stream().filter(o -> o.getId().equals(id)).findFirst();
    }

    /**
     * Returns the placement index of an object.
     *
     * @param id the object id
     * @return the index, or -1 if not found
     */
    public int indexOf(String id) {
        for (int i = 0; i < objects.size(); i++) {
            if (objects.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Sums the prices of every {@link Priceable} object in the room.
     *
     * @return the total cost
     */
    public double getTotalCost() {
        return getObjectsOfType(Priceable.class).stream().mapToDouble(Priceable::getPrice).sum();
    }

    /**
     * Adds an object at the end of the placement order.
     *
     * @param object the object to add
     * @return {@code true} if added; {@code false} if its footprint is outside the room
     * @throws NullPointerException     if {@code object} is null
     * @throws IllegalArgumentException if an object with the same id is already in the room
     */
    public boolean addObject(RoomObject object) {
        return insertObject(objects.size(), object);
    }

    /**
     * Inserts an object at a specific placement index (used to restore deleted objects on undo).
     *
     * @param index  position in {@code [0, getObjectCount()]}
     * @param object the object to insert
     * @return {@code true} if inserted; {@code false} if its footprint is outside the room
     * @throws NullPointerException      if {@code object} is null
     * @throws IllegalArgumentException  if an object with the same id is already in the room
     * @throws IndexOutOfBoundsException if {@code index} is out of range
     */
    public boolean insertObject(int index, RoomObject object) {
        Objects.requireNonNull(object, "object must not be null");
        if (index < 0 || index > objects.size()) {
            throw new IndexOutOfBoundsException("index " + index + " out of range 0.." + objects.size());
        }
        if (indexOf(object.getId()) >= 0) {
            throw new IllegalArgumentException("Duplicate object id: " + object.getId());
        }
        if (!isInside(object.getBounds())) {
            return false;
        }
        objects.add(index, object);
        return true;
    }

    /**
     * Removes an object.
     *
     * @param id the id of the object to remove
     * @return {@code true} if it was removed; {@code false} if no such object exists
     */
    public boolean removeObject(String id) {
        int index = indexOf(id);
        if (index < 0) {
            return false;
        }
        objects.remove(index);
        return true;
    }

    /**
     * Moves an object so the top-left of its footprint is at {@code (x, y)}.
     *
     * @param id the object id
     * @param x  new left edge (cm)
     * @param y  new top edge (cm)
     * @return {@code true} if moved; {@code false} if not found or the new position is outside the room
     */
    public boolean moveObject(String id, double x, double y) {
        Optional<RoomObject> found = findById(id);
        if (found.isEmpty() || !Double.isFinite(x) || !Double.isFinite(y)) {
            return false;
        }
        RoomObject object = found.get();
        return setObjectPlacement(id, x, y, object.getRotation());
    }

    /**
     * Rotates a {@link Rotatable} object around its center to an absolute angle.
     *
     * @param id      the object id
     * @param degrees target rotation, a multiple of 90 (normalized to 0..270)
     * @return {@code true} if rotated; {@code false} if not found, not rotatable, or the rotated
     *         footprint would extend outside the room
     * @throws IllegalArgumentException if {@code degrees} is not a multiple of 90
     */
    public boolean rotateObject(String id, int degrees) {
        int target = Rotatable.normalizeRotation(degrees);
        Optional<RoomObject> found = findById(id);
        if (found.isEmpty() || !(found.get() instanceof Rotatable rotatable)) {
            return false;
        }
        Rect rotated = rotatable.getBoundsAfterRotation(target);
        if (!isInside(rotated)) {
            return false;
        }
        found.get().applyPlacement(rotated.x(), rotated.y(), target);
        return true;
    }

    /**
     * Rotates an object 90 degrees clockwise around its center.
     *
     * @param id the object id
     * @return {@code true} if rotated; {@code false} if the rotation is not possible
     */
    public boolean rotateObjectClockwise(String id) {
        return findById(id)
                .map(o -> rotateObject(id, o.getRotation() + Rotatable.QUARTER_TURN))
                .orElse(false);
    }

    /**
     * Sets position and rotation together in one validated step (used by undo to restore an exact state).
     *
     * @param id       the object id
     * @param x        new left edge (cm)
     * @param y        new top edge (cm)
     * @param rotation new rotation, a multiple of 90
     * @return {@code true} if applied; {@code false} if not found or the result is outside the room
     * @throws IllegalArgumentException if {@code rotation} is not a multiple of 90
     */
    public boolean setObjectPlacement(String id, double x, double y, int rotation) {
        Optional<RoomObject> found = findById(id);
        if (found.isEmpty() || !Double.isFinite(x) || !Double.isFinite(y)) {
            return false;
        }
        RoomObject object = found.get();
        if (!isInside(object.boundsForPlacement(x, y, rotation))) {
            return false;
        }
        object.applyPlacement(x, y, rotation);
        return true;
    }

    /**
     * Changes an object's unrotated size, keeping its top-left corner fixed.
     *
     * @param id        the object id
     * @param newWidth  new unrotated width (cm)
     * @param newHeight new unrotated height (cm)
     * @return {@code true} if resized; {@code false} if not found, a size is not positive, or the
     *         result is outside the room
     */
    public boolean resizeObject(String id, double newWidth, double newHeight) {
        Optional<RoomObject> found = findById(id);
        if (found.isEmpty() || !Double.isFinite(newWidth) || !Double.isFinite(newHeight)
                || newWidth <= 0 || newHeight <= 0) {
            return false;
        }
        RoomObject object = found.get();
        if (!isInside(object.boundsForSize(newWidth, newHeight))) {
            return false;
        }
        object.applySize(newWidth, newHeight);
        return true;
    }
}
