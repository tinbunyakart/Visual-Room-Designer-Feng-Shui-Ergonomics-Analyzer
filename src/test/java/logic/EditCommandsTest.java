package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Bed;
import model.Desk;
import model.Door;
import model.Rect;
import model.Room;

/**
 * Tests the editing commands added for the UI: set placement, rename, price change and clear room.
 */
class EditCommandsTest {

    private Room room;
    private CommandHistory history;

    @BeforeEach
    void setUp() {
        room = new Room(400, 350, 0);
        history = new CommandHistory();
    }

    @Test
    @DisplayName("SetPlacement moves a door to another wall (new rotation) and undo puts it back")
    void setPlacement() {
        Door door = new Door(100, 0);
        room.addObject(door);
        assertTrue(history.execute(new SetPlacementCommand(room, door.getId(), 390, 100, 90)));
        assertEquals(new Rect(390, 100, 10, 90), door.getBounds());
        history.undo();
        assertEquals(new Rect(100, 0, 90, 10), door.getBounds());
        assertEquals(0, door.getRotation());
        assertFalse(history.execute(new SetPlacementCommand(room, door.getId(), 395, 100, 90)), "out of bounds");
    }

    @Test
    @DisplayName("Rename applies, undoes, and rejects blank or unchanged names")
    void rename() {
        Bed bed = new Bed(0, 0);
        room.addObject(bed);
        assertTrue(history.execute(new RenameObjectCommand(room, bed.getId(), "  Guest bed ")));
        assertEquals("Guest bed", bed.getName());
        history.undo();
        assertEquals("Bed", bed.getName());
        assertFalse(history.execute(new RenameObjectCommand(room, bed.getId(), " ")));
        assertFalse(history.execute(new RenameObjectCommand(room, bed.getId(), "Bed")));
        assertFalse(history.execute(new RenameObjectCommand(room, bed.getId(), " Bed ")));
    }

    @Test
    @DisplayName("Price change applies to furniture only and is undoable")
    void price() {
        Desk desk = new Desk(0, 0);
        Door door = new Door(250, 0);
        room.addObject(desk);
        room.addObject(door);
        assertTrue(history.execute(new SetPriceCommand(room, desk.getId(), 999)));
        assertEquals(999, desk.getPrice());
        history.undo();
        assertEquals(Desk.DEFAULT_PRICE, desk.getPrice());
        assertFalse(history.execute(new SetPriceCommand(room, door.getId(), 10)), "doors have no price");
        assertFalse(history.execute(new SetPriceCommand(room, desk.getId(), -1)));
    }

    @Test
    @DisplayName("Clear Room removes everything; undo restores all objects in order; empty room is a no-op")
    void clearRoom() {
        Bed bed = new Bed(0, 0);
        Desk desk = new Desk(200, 0);
        room.addObject(bed);
        room.addObject(desk);
        assertTrue(history.execute(new ClearRoomCommand(room)));
        assertEquals(0, room.getObjectCount());
        history.undo();
        assertEquals(List.of(bed, desk), room.getObjects());
        history.redo();
        assertEquals(0, room.getObjectCount());
        assertFalse(history.execute(new ClearRoomCommand(room)));
    }
}
