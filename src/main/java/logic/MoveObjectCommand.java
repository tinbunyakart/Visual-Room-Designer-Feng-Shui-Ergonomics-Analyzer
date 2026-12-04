package logic;

import model.Room;
import model.RoomObject;

/**
 * Moves an object to a new top-left position; undo moves it back.
 */
public class MoveObjectCommand extends RoomCommand {

    private final double newX;
    private final double newY;
    private double oldX;
    private double oldY;

    /**
     * Creates the command.
     *
     * @param room     the room
     * @param objectId id of the object to move
     * @param newX     target left edge (cm)
     * @param newY     target top edge (cm)
     */
    public MoveObjectCommand(Room room, String objectId, double newX, double newY) {
        super(room, objectId);
        this.newX = newX;
        this.newY = newY;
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
        return getRoom().moveObject(getObjectId(), newX, newY);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void undo() {
        getRoom().moveObject(getObjectId(), oldX, oldY);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return describe("Move");
    }
}
