package logic;

import java.util.Objects;

import model.Room;
import model.RoomObject;

/**
 * Places a new object in the room; undo removes it again.
 */
public class PlaceObjectCommand extends RoomCommand {

    private final RoomObject object;

    /**
     * Creates the command.
     *
     * @param room   the room
     * @param object the object to place
     * @throws NullPointerException if an argument is null
     */
    public PlaceObjectCommand(Room room, RoomObject object) {
        super(room, Objects.requireNonNull(object, "object must not be null").getId());
        this.object = object;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean execute() {
        return getRoom().addObject(object);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void undo() {
        getRoom().removeObject(object.getId());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return "Place " + object.getTypeName();
    }
}
