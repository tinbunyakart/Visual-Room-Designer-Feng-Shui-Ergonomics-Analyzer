package logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import model.Bed;
import model.Chair;
import model.Desk;
import model.Rect;
import model.Room;
import model.Wardrobe;

/**
 * Tests undo/redo for placing, moving, deleting, rotating and resizing objects.
 */
class CommandHistoryTest {

    private Room room;
    private CommandHistory history;

    @BeforeEach
    void setUp() {
        room = new Room(400, 350, 0);
        history = new CommandHistory();
    }

    @Test
    @DisplayName("Place -> undo removes the object -> redo puts it back")
    void placeUndoRedo() {
        Bed bed = new Bed(0, 0);
        assertTrue(history.execute(new PlaceObjectCommand(room, bed)));
        assertEquals(1, room.getObjectCount());
        assertTrue(history.undo());
        assertEquals(0, room.getObjectCount());
        assertTrue(history.redo());
        assertTrue(room.findById(bed.getId()).isPresent());
    }

    @Test
    @DisplayName("Move -> undo restores the previous position -> redo moves again")
    void moveUndoRedo() {
        Desk desk = new Desk(0, 0);
        room.addObject(desk);
        history.execute(new MoveObjectCommand(room, desk.getId(), 200, 100));
        assertEquals(200, desk.getX());
        history.undo();
        assertEquals(0, desk.getX());
        assertEquals(0, desk.getY());
        history.redo();
        assertEquals(100, desk.getY());
    }

    @Test
    @DisplayName("Delete -> undo restores the same object at its original index")
    void deleteRestoresIndex() {
        Bed a = new Bed(0, 0);
        Desk b = new Desk(200, 0);
        Chair c = new Chair(300, 300);
        room.addObject(a);
        room.addObject(b);
        room.addObject(c);
        history.execute(new DeleteObjectCommand(room, b.getId()));
        assertEquals(List.of(a, c), room.getObjects());
        history.undo();
        assertEquals(List.of(a, b, c), room.getObjects());
    }

    @Test
    @DisplayName("Rotate -> undo restores the exact previous footprint and rotation")
    void rotateUndo() {
        Wardrobe w = new Wardrobe(100, 100);
        room.addObject(w);
        Rect before = w.getBounds();
        history.execute(new RotateObjectCommand(room, w.getId(), 90));
        assertEquals(90, w.getRotation());
        history.undo();
        assertEquals(0, w.getRotation());
        assertEquals(before, w.getBounds());
        history.redo();
        assertEquals(new Rect(120, 80, 60, 100), w.getBounds());
    }

    @Test
    @DisplayName("Resize -> undo restores the previous size")
    void resizeUndo() {
        Desk desk = new Desk(0, 0);
        room.addObject(desk);
        history.execute(new ResizeObjectCommand(room, desk.getId(), 150, 80));
        assertEquals(150, desk.getWidth());
        history.undo();
        assertEquals(Desk.DEFAULT_WIDTH, desk.getWidth());
        assertEquals(Desk.DEFAULT_HEIGHT, desk.getHeight());
    }

    @Test
    @DisplayName("A command the room rejects (rotation out of bounds) is not recorded")
    void rejectedCommandNotRecorded() {
        Wardrobe w = new Wardrobe(0, 0);
        room.addObject(w);
        assertFalse(history.execute(new RotateObjectCommand(room, w.getId(), 90)));
        assertFalse(history.execute(new MoveObjectCommand(room, w.getId(), 999, 0)));
        assertFalse(history.execute(new DeleteObjectCommand(room, "missing")));
        assertFalse(history.canUndo());
    }

    @Test
    @DisplayName("Executing a new command after undo clears the redo stack")
    void newCommandClearsRedo() {
        Desk desk = new Desk(0, 0);
        room.addObject(desk);
        history.execute(new MoveObjectCommand(room, desk.getId(), 10, 10));
        history.undo();
        assertTrue(history.canRedo());
        history.execute(new MoveObjectCommand(room, desk.getId(), 20, 20));
        assertFalse(history.canRedo());
        assertFalse(history.redo());
    }

    @Test
    @DisplayName("Multiple undos walk back in reverse order")
    void multipleUndos() {
        Desk desk = new Desk(0, 0);
        room.addObject(desk);
        history.execute(new MoveObjectCommand(room, desk.getId(), 10, 0));
        history.execute(new MoveObjectCommand(room, desk.getId(), 20, 0));
        history.execute(new MoveObjectCommand(room, desk.getId(), 30, 0));
        history.undo();
        history.undo();
        assertEquals(10, desk.getX());
        assertEquals(1, history.getUndoCount());
    }

    @Test
    @DisplayName("Undo/redo on an empty history return false")
    void emptyHistory() {
        assertFalse(history.undo());
        assertFalse(history.redo());
        assertEquals(Optional.empty(), history.getUndoDescription());
    }

    @Test
    @DisplayName("History keeps at most maxSize steps and drops the oldest")
    void maxSize() {
        CommandHistory small = new CommandHistory(2);
        Desk desk = new Desk(0, 0);
        room.addObject(desk);
        small.execute(new MoveObjectCommand(room, desk.getId(), 10, 0));
        small.execute(new MoveObjectCommand(room, desk.getId(), 20, 0));
        small.execute(new MoveObjectCommand(room, desk.getId(), 30, 0));
        assertEquals(2, small.getUndoCount());
        small.undo();
        small.undo();
        assertFalse(small.undo());
        assertEquals(10, desk.getX(), "the first move can no longer be undone");
        assertThrows(IllegalArgumentException.class, () -> new CommandHistory(0));
    }

    @Test
    @DisplayName("Descriptions name the action and object type; clear() forgets everything")
    void descriptionsAndClear() {
        Bed bed = new Bed(0, 0);
        history.execute(new PlaceObjectCommand(room, bed));
        assertEquals(Optional.of("Place Bed"), history.getUndoDescription());
        history.execute(new MoveObjectCommand(room, bed.getId(), 10, 10));
        assertEquals(Optional.of("Move Bed"), history.getUndoDescription());
        history.undo();
        assertEquals(Optional.of("Move Bed"), history.getRedoDescription());
        history.clear();
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
    }
}
