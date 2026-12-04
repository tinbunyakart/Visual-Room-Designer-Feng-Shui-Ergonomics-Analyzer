package logic;

import model.Room;
import model.RoomObject;

/**
 * Rotates an object around its center to an absolute angle; undo restores the exact previous
 * position and rotation in one validated step.
 */
public class RotateObjectCommand extends RoomCommand {

    private final int newRotation;
    private double oldX;
    private double oldY;
    private int oldRotation;

    /**
     * Creates the command.
     *
     * @param room        the room
     * @param objectId    id of the object to rotate
     * @param newRotation target rotation, a multiple of 90
     */
    public RotateObjectCommand(Room room, String objectId, int newRotation) {
        super(room, objectId);
        this.newRotation = newRotation;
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
        oldX = target.getX();
        oldY = target.getY();
        oldRotation = target.getRotation();
        return getRoom().rotateObject(getObjectId(), newRotation);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void undo() {
        getRoom().setObjectPlacement(getObjectId(), oldX, oldY, oldRotation);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return describe("Rotate");
    }
}
