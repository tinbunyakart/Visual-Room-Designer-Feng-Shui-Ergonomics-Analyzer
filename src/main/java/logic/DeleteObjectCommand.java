package logic;

import model.Room;
import model.RoomObject;

/**
 * Deletes an object; undo restores the same object at its original placement index.
 */
public class DeleteObjectCommand extends RoomCommand {

    private RoomObject removed;
    private int removedIndex = -1;

    /**
     * Creates the command.
     *
     * @param room     the room
     * @param objectId id of the object to delete
     */
    public DeleteObjectCommand(Room room, String objectId) {
        super(room, objectId);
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
        removedIndex = getRoom().indexOf(getObjectId());
        removed = target;
        return getRoom().removeObject(getObjectId());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void undo() {
        if (removed != null) {
            getRoom().insertObject(removedIndex, removed);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return removed != null ? "Delete " + removed.getTypeName() : describe("Delete");
    }
}
