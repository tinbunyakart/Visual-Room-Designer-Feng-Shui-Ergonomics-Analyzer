package logic;

import model.Room;
import model.RoomObject;

/**
 * Changes an object's unrotated size; undo restores the previous size.
 */
public class ResizeObjectCommand extends RoomCommand {

    private final double newWidth;
    private final double newHeight;
    private double oldWidth;
    private double oldHeight;

    /**
     * Creates the command.
     *
     * @param room      the room
     * @param objectId  id of the object to resize
     * @param newWidth  new unrotated width (cm)
     * @param newHeight new unrotated height (cm)
     */
    public ResizeObjectCommand(Room room, String objectId, double newWidth, double newHeight) {
        super(room, objectId);
        this.newWidth = newWidth;
        this.newHeight = newHeight;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean execute() {
        RoomObject target = findTarget();
        if (target == null) {
            return false;
        }
        oldWidth = target.getWidth();
        oldHeight = target.getHeight();
        return getRoom().resizeObject(getObjectId(), newWidth, newHeight);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void undo() {
        getRoom().resizeObject(getObjectId(), oldWidth, oldHeight);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return describe("Resize");
    }
}
