package logic;

import model.Room;
import model.RoomObject;

/**
 * Renames an object; undo restores the previous name.
 */
public class RenameObjectCommand extends RoomCommand {

    private final String newName;
    private String oldName;

    /**
     * Creates the command.
     *
     * @param room     the room
     * @param objectId id of the object
     * @param newName  the new name
     */
    public RenameObjectCommand(Room room, String objectId, String newName) {
        super(room, objectId);
        this.newName = newName;
    }

    /**
     * Applies the new name.
     *
     * @return {@code false} if the object is missing, or the name is blank or unchanged
     */
    @Override
    public boolean execute() {
        RoomObject target = findTarget();
        if (target == null || newName == null || newName.isBlank() || newName.strip().equals(target.getName())) {
            return false;
        }
        oldName = target.getName();
        target.setName(newName.strip());
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void undo() {
        RoomObject target = findTarget();
        if (target != null && oldName != null) {
            target.setName(oldName);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return describe("Rename");
    }
}
