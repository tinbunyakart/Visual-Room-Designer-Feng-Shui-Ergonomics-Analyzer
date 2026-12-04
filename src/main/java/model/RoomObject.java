package model;

import java.util.Objects;
import java.util.UUID;

/**
 * Abstract base of everything that can be placed on the floor plan (furniture, doors and windows).
 *
 * <p>Stores the shared identity and geometry: a unique {@code id}, a display {@code name}, the
 * top-left position {@code (x, y)} of the current footprint, the unrotated {@code width} and
 * {@code height}, and the clockwise {@code rotation}. At rotation 0 an object's front faces
 * {@link Direction#SOUTH}; for example a bed's headboard is at the top and its foot at the bottom.</p>
 *
 * <p>Geometry mutators are package-private so only {@link Room} can move, rotate or resize an
 * object, after validating that the result stays inside the room.</p>
 */
public abstract class RoomObject {

    private final String id;
    private String name;
    private double x;
    private double y;
    private double width;
    private double height;
    private int rotation;

    /**
     * Creates an object with full state; used when loading a saved plan.
     *
     * @param id       unique, non-blank identifier
     * @param name     non-blank display name
     * @param x        left edge of the current footprint (cm)
     * @param y        top edge of the current footprint (cm)
     * @param width    unrotated width (cm), positive
     * @param height   unrotated height/depth (cm), positive
     * @param rotation clockwise rotation; a multiple of 90
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected RoomObject(String id, String name, double x, double y, double width, double height, int rotation) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.x = requireFinite(x, "x");
        this.y = requireFinite(y, "y");
        this.width = requirePositive(width, "width");
        this.height = requirePositive(height, "height");
        this.rotation = Rotatable.normalizeRotation(rotation);
    }

    /**
     * Creates an unrotated object with a freshly generated random id.
     *
     * @param name   non-blank display name
     * @param x      left edge (cm)
     * @param y      top edge (cm)
     * @param width  width (cm), positive
     * @param height height/depth (cm), positive
     */
    protected RoomObject(String name, double x, double y, double width, double height) {
        this(UUID.randomUUID().toString(), name, x, y, width, height, 0);
    }

    /**
     * Returns a short, human-readable type label such as {@code "Bed"}. It is also used as the
     * type discriminator when saving to JSON.
     *
     * @return the type name
     */
    public abstract String getTypeName();

    /**
     * Tells whether this object may legitimately share floor space with {@code other}
     * (for example, a chair tucked under a desk). The default is {@code false};
     * subclasses override it to allow specific overlaps.
     *
     * @param other the other object
     * @return {@code true} if overlapping {@code other} is allowed
     */
    public boolean canOverlap(RoomObject other) {
        return false;
    }

    /**
     * Returns the unique identifier.
     *
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the display name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Renames the object. Renaming does not affect geometry, so it is public.
     *
     * @param name the new non-blank name
     * @throws IllegalArgumentException if {@code name} is blank
     */
    public void setName(String name) {
        this.name = requireText(name, "name");
    }

    /**
     * Returns the left edge of the current footprint.
     *
     * @return x in cm
     */
    public double getX() {
        return x;
    }

    /**
     * Returns the top edge of the current footprint.
     *
     * @return y in cm
     */
    public double getY() {
        return y;
    }

    /**
     * Returns the unrotated width.
     *
     * @return the width in cm
     */
    public double getWidth() {
        return width;
    }

    /**
     * Returns the unrotated height (depth on the floor plan).
     *
     * @return the height in cm
     */
    public double getHeight() {
        return height;
    }

    /**
     * Returns the clockwise rotation.
     *
     * @return 0, 90, 180 or 270
     */
    public int getRotation() {
        return rotation;
    }

    /**
     * Returns the direction the front side faces: {@link Direction#SOUTH} at rotation 0,
     * turning clockwise with the rotation.
     *
     * @return the facing direction
     */
    public Direction getFacing() {
        return Direction.SOUTH.rotateClockwise(rotation / Rotatable.QUARTER_TURN);
    }

    /**
     * Returns the current footprint. At 90 and 270 degrees the width and height are swapped.
     *
     * @return the bounds in room coordinates
     */
    public Rect getBounds() {
        return boundsAt(x, y, rotation, width, height);
    }

    /**
     * Computes the footprint after rotating around the current center to {@code degrees}.
     * Subclasses use this to implement {@link Rotatable#getBoundsAfterRotation(int)}.
     *
     * @param degrees target rotation; any multiple of 90
     * @return the predicted bounds
     */
    protected final Rect computeRotatedBounds(int degrees) {
        int target = Rotatable.normalizeRotation(degrees);
        Rect current = getBounds();
        boolean swap = isQuarterOrThreeQuarter(target);
        double newWidth = swap ? height : width;
        double newHeight = swap ? width : height;
        return new Rect(current.centerX() - newWidth / 2.0, current.centerY() - newHeight / 2.0,
                newWidth, newHeight);
    }

    /**
     * Computes the footprint for a hypothetical placement of this object.
     *
     * @param newX        left edge
     * @param newY        top edge
     * @param newRotation rotation (normalized)
     * @return the bounds the object would occupy
     */
    Rect boundsForPlacement(double newX, double newY, int newRotation) {
        return boundsAt(newX, newY, Rotatable.normalizeRotation(newRotation), width, height);
    }

    /**
     * Computes the footprint for a hypothetical size of this object at its current position.
     *
     * @param newWidth  unrotated width
     * @param newHeight unrotated height
     * @return the bounds the object would occupy
     */
    Rect boundsForSize(double newWidth, double newHeight) {
        return boundsAt(x, y, rotation, newWidth, newHeight);
    }

    /**
     * Applies a position and rotation. Only {@link Room} calls this, after validation.
     *
     * @param newX        left edge
     * @param newY        top edge
     * @param newRotation rotation, a multiple of 90
     */
    void applyPlacement(double newX, double newY, int newRotation) {
        this.x = requireFinite(newX, "x");
        this.y = requireFinite(newY, "y");
        this.rotation = Rotatable.normalizeRotation(newRotation);
    }

    /**
     * Applies a new unrotated size. Only {@link Room} calls this, after validation.
     *
     * @param newWidth  positive width
     * @param newHeight positive height
     */
    void applySize(double newWidth, double newHeight) {
        this.width = requirePositive(newWidth, "width");
        this.height = requirePositive(newHeight, "height");
    }

    /**
     * Returns a debugging representation including type, name and geometry.
     *
     * @return a descriptive string
     */
    @Override
    public String toString() {
        return String.format("%s[id=%s, name=%s, x=%.1f, y=%.1f, w=%.1f, h=%.1f, rot=%d]",
                getTypeName(), id, name, x, y, width, height, rotation);
    }

    private static Rect boundsAt(double x, double y, int rotation, double width, double height) {
        return isQuarterOrThreeQuarter(rotation)
                ? new Rect(x, y, height, width)
                : new Rect(x, y, width, height);
    }

    private static boolean isQuarterOrThreeQuarter(int rotation) {
        return rotation == 90 || rotation == 270;
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }

    private static double requireFinite(double value, String field) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(field + " must be a finite number: " + value);
        }
        return value;
    }

    private static double requirePositive(double value, String field) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(field + " must be a positive number: " + value);
        }
        return value;
    }
}
