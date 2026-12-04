package logic;

import java.util.Objects;

import model.Room;
import model.RoomObject;

/**
 * Shared state of the commands that edit one object in a room: the room and the target object id.
 */
public abstract class RoomCommand implements Command {

    private final Room room;
    private final String objectId;

    /**
     * Creates a command targeting one object.
     *
     * @param room     the room to edit
     * @param objectId id of the target object
     * @throws NullPointerException if an argument is null
     */
    protected RoomCommand(Room room, String objectId) {
        this.room = Objects.requireNonNull(room, "room must not be null");
        this.objectId = Objects.requireNonNull(objectId, "objectId must not be null");
    }

    /**
     * Returns the room being edited.
     *
     * @return the room
     */
    protected Room getRoom() {
        return room;
    }

    /**
     * Returns the id of the target object.
     *
     * @return the object id
     */
    public String getObjectId() {
        return objectId;
    }

    /**
     * Builds a description such as {@code "Move Bed"} from a verb and the target's type name.
     *
     * @param verb the action verb
     * @return the description, or just the verb if the object is not in the room
     */
    protected String describe(String verb) {
        return room.findById(objectId).map(o -> verb + " " + o.getTypeName()).orElse(verb);
    }

    /**
     * Looks up the target object.
     *
     * @return the object, or {@code null} if it is not in the room
     */
    protected RoomObject findTarget() {
        return room.findById(objectId).orElse(null);
    }
}
