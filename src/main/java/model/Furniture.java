package model;

/**
 * Abstract base of all movable, rotatable and purchasable furniture.
 *
 * <p>Adds a {@code price} to {@link RoomObject} and defines polymorphic hooks the analysis
 * rules query instead of checking concrete types:</p>
 * <ul>
 *   <li>{@link #getRequiredFrontClearance()}: free space needed in front of the item to use it;</li>
 *   <li>{@link #isEasilyMovable()}: whether the item is light enough to be ignored as a fixed obstacle;</li>
 *   <li>{@link #isFloorCovering()}: whether the item lies flat on the floor and can be walked or stood on;</li>
 *   <li>{@link #canTuckChairUnder()}: whether a chair may be pushed under the item.</li>
 * </ul>
 */
public abstract class Furniture extends RoomObject implements Rotatable, Collidable, Priceable {

    private double price;

    /**
     * Creates furniture with full state.
     *
     * @param id       unique identifier
     * @param name     display name
     * @param x        left edge (cm)
     * @param y        top edge (cm)
     * @param width    unrotated width (cm)
     * @param height   unrotated height/depth (cm)
     * @param rotation clockwise rotation, a multiple of 90
     * @param price    purchase price, not negative
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Furniture(String id, String name, double x, double y, double width, double height,
                        int rotation, double price) {
        super(id, name, x, y, width, height, rotation);
        this.price = requireValidPrice(price);
    }

    /**
     * Creates unrotated furniture with a generated id.
     *
     * @param name   display name
     * @param x      left edge (cm)
     * @param y      top edge (cm)
     * @param width  width (cm)
     * @param height height/depth (cm)
     * @param price  purchase price, not negative
     */
    protected Furniture(String name, double x, double y, double width, double height, double price) {
        super(name, x, y, width, height);
        this.price = requireValidPrice(price);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getPrice() {
        return price;
    }

    /**
     * Changes the purchase price.
     *
     * @param price the new price, not negative
     * @throws IllegalArgumentException if {@code price} is negative or not finite
     */
    public void setPrice(double price) {
        this.price = requireValidPrice(price);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Rect getBoundsAfterRotation(int degrees) {
        return computeRotatedBounds(degrees);
    }

    /**
     * Returns how much free space (cm) is needed in front of this item to use it comfortably.
     * The default is 0 (no requirement); subclasses such as {@link Wardrobe} override it.
     *
     * @return the required front clearance in cm
     */
    public double getRequiredFrontClearance() {
        return 0.0;
    }

    /**
     * Tells whether this item is light enough to be pushed aside, so walkway checks do not treat
     * it as a fixed obstacle. The default is {@code false}.
     *
     * @return {@code true} if easily movable
     */
    public boolean isEasilyMovable() {
        return false;
    }

    /**
     * Tells whether this item lies flat on the floor (for example a {@link Rug}), so people can
     * walk over it and other furniture may stand on top of it. Floor coverings are ignored as
     * obstacles by the walkway and door-swing checks and do not reduce the usable floor area,
     * but they still count toward the budget. The default is {@code false}.
     *
     * @return {@code true} if this item is a walkable floor covering
     */
    public boolean isFloorCovering() {
        return false;
    }

    /**
     * Tells whether a {@link Chair} may be tucked under this item (for example a {@link Desk} or a
     * {@link DiningTable}). The default is {@code false}.
     *
     * @return {@code true} if chairs may overlap this item's footprint
     */
    public boolean canTuckChairUnder() {
        return false;
    }

    private static double requireValidPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("price must be a non-negative number: " + price);
        }
        return price;
    }
}
