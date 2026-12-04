package logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import model.Room;
import model.RoomObject;

/**
 * Removes every object from the room; undo puts them all back in their original order.
 */
public class ClearRoomCommand implements Command {

    private final Room room;
    private final List<RoomObject> removed = new ArrayList<>();

    /**
     * Creates the command.
     *
     * @param room the room to clear
     * @throws NullPointerException if {@code room} is null
     */
    public ClearRoomCommand(Room room) {
        this.room = Objects.requireNonNull(room, "room must not be null");
    }

    /**
     * Removes all objects.
     *
     * @return {@code false} if the room was already empty
     */
    @Override
    public boolean execute() {
        if (room.getObjectCount() == 0) {
            return false;
        }
        removed.clear();
        removed.addAll(room.getObjects());
        for (RoomObject object : removed) {
            room.removeObject(object.getId());
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void undo() {
        for (RoomObject object : removed) {
            room.addObject(object);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return "Clear Room";
    }
}
