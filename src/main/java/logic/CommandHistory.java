package logic;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.Optional;

/**
 * Undo/redo history built from two stacks of {@link Command}s.
 *
 * <p>Executing a new command clears the redo stack, as in typical editors. Commands the room
 * rejects are not recorded. The oldest entries are dropped once {@link #getMaxSize()} is reached.</p>
 */
public class CommandHistory {

    /** Default number of undoable steps kept. */
    public static final int DEFAULT_MAX_SIZE = 100;

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final int maxSize;

    /**
     * Creates a history keeping up to {@link #DEFAULT_MAX_SIZE} steps.
     */
    public CommandHistory() {
        this(DEFAULT_MAX_SIZE);
    }

    /**
     * Creates a history with a custom limit.
     *
     * @param maxSize maximum number of undoable steps, at least 1
     * @throws IllegalArgumentException if {@code maxSize} is less than 1
     */
    public CommandHistory(int maxSize) {
        if (maxSize < 1) {
            throw new IllegalArgumentException("maxSize must be at least 1: " + maxSize);
        }
        this.maxSize = maxSize;
    }

    /**
     * Executes a command and records it if it succeeds.
     *
     * @param command the command to run
     * @return {@code true} if it was applied and recorded
     * @throws NullPointerException if {@code command} is null
     */
    public boolean execute(Command command) {
        Objects.requireNonNull(command, "command must not be null");
        if (!command.execute()) {
            return false;
        }
        undoStack.push(command);
        if (undoStack.size() > maxSize) {
            undoStack.removeLast();
        }
        redoStack.clear();
        return true;
    }

    /**
     * Undoes the most recent command.
     *
     * @return {@code true} if something was undone; {@code false} if there is nothing to undo
     */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        Command command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        return true;
    }

    /**
     * Re-applies the most recently undone command.
     *
     * @return {@code true} if something was redone; {@code false} if there is nothing to redo or
     *         the room rejected it
     */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        Command command = redoStack.pop();
        if (!command.execute()) {
            return false;
        }
        undoStack.push(command);
        return true;
    }

    /**
     * Tells whether there is something to undo.
     *
     * @return {@code true} if the undo stack is not empty
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * Tells whether there is something to redo.
     *
     * @return {@code true} if the redo stack is not empty
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * Describes the command that {@link #undo()} would revert.
     *
     * @return the description, or empty if there is nothing to undo
     */
    public Optional<String> getUndoDescription() {
        return Optional.ofNullable(undoStack.peek()).map(Command::getDescription);
    }

    /**
     * Describes the command that {@link #redo()} would re-apply.
     *
     * @return the description, or empty if there is nothing to redo
     */
    public Optional<String> getRedoDescription() {
        return Optional.ofNullable(redoStack.peek()).map(Command::getDescription);
    }

    /**
     * Returns the maximum number of undoable steps.
     *
     * @return the limit
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Returns the number of steps that can currently be undone.
     *
     * @return the undo stack size
     */
    public int getUndoCount() {
        return undoStack.size();
    }

    /**
     * Forgets all history (for example after loading a new plan).
     */
    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
