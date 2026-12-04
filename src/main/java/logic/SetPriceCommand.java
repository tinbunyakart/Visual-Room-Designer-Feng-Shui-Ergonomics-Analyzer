package logic;

import model.Furniture;
import model.Room;

/**
 * Changes the price of a furniture item; undo restores the previous price.
 */
public class SetPriceCommand extends RoomCommand {

    private final double newPrice;
    private double oldPrice;

    /**
     * Creates the command.
     *
     * @param room     the room
     * @param objectId id of the furniture item
     * @param newPrice the new price
     */
    public SetPriceCommand(Room room, String objectId, double newPrice) {
        super(room, objectId);
        this.newPrice = newPrice;
    }

    /**
     * Applies the new price.
     *
     * @return {@code false} if the object is missing, not furniture, the price is invalid, or unchanged
     */
    @Override
    public boolean execute() {
        if (!(findTarget() instanceof Furniture furniture) || !Double.isFinite(newPrice) || newPrice < 0
                || furniture.getPrice() == newPrice) {
            return false;
        }
        oldPrice = furniture.getPrice();
        furniture.setPrice(newPrice);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void undo() {
        if (findTarget() instanceof Furniture furniture) {
            furniture.setPrice(oldPrice);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return describe("Change price of");
    }
}
