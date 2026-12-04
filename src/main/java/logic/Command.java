package logic;

/**
 * A reversible edit to a room (Command pattern). {@link CommandHistory} stores executed commands
 * so they can be undone and redone without knowing what kind of edit each one is.
 */
public interface Command {

    /**
     * Applies the edit. It is also called again on redo.
     *
     * @return {@code true} if the edit was applied; {@code false} if the room rejected it
     *         (in which case the room is unchanged)
     */
    boolean execute();

    /**
     * Reverts the edit. Only called after a successful {@link #execute()}.
     */
    void undo();

    /**
     * Returns a short description for menus, such as "Move Bed".
     *
     * @return the description
     */
    String getDescription();
}
