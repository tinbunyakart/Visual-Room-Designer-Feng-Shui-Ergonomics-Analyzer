package logic;

import model.Room;
import model.RoomObject;

/**
 * Moves an object and sets its rotation in one step, for example dragging a door from one wall to
 * another; undo restores the previous position and rotation.
 */
public class SetPlacementCommand extends RoomCommand {

    private final double newX;
    private final double newY;
    private final int newRotation;
    private double oldX;
    private double oldY;
    private int oldRotation;

    /**
     * Creates the command.
     *
     * @param room        the room
     * @param objectId    id of the object
     * @param newX        target left edge (cm)
     * @param newY        target top edge (cm)
     * @param newRotation target rotation, a multiple of 90
     */
    public SetPlacementCommand(Room room, String objectId, double newX, double newY, int newRotation) {
        super(room, objectId);
        this.newX = newX;
        this.newY = newY;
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
        return getRoom().setObjectPlacement(getObjectId(), newX, newY, newRotation);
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
        return describe("Move");
    }
}
