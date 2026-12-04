package controller;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import logic.Command;
import logic.CommandHistory;
import logic.RoomAnalyzer;
import model.AnalysisResult;
import model.Room;
import model.RoomObject;

/**
 * Shared editor state for all controllers: the current {@link Room}, the undo/redo
 * {@link CommandHistory}, the {@link RoomAnalyzer} and its latest result, the selection, the
 * objects highlighted from the issue list, the open file, and whether there are unsaved changes.
 *
 * <p>State is exposed as JavaFX observable properties, so views refresh by listening instead of
 * being called from everywhere. {@link #revisionProperty()} increases after every change to the room.</p>
 */
public class EditorSession {

    private final ObjectProperty<Room> room = new SimpleObjectProperty<>();
    private final CommandHistory history = new CommandHistory();
    private final RoomAnalyzer analyzer = new RoomAnalyzer();
    private final ObjectProperty<AnalysisResult> analysis = new SimpleObjectProperty<>();
    private final ObjectProperty<String> selectedId = new SimpleObjectProperty<>();
    private final ObjectProperty<Set<String>> highlightedIds = new SimpleObjectProperty<>(Set.of());
    private final ObjectProperty<Path> currentFile = new SimpleObjectProperty<>();
    private final BooleanProperty dirty = new SimpleBooleanProperty(false);
    private final IntegerProperty revision = new SimpleIntegerProperty(0);

    /**
     * Creates a session editing the given room.
     *
     * @param initialRoom the starting room
     */
    public EditorSession(Room initialRoom) {
        room.set(Objects.requireNonNull(initialRoom));
        analyze();
    }

    /**
     * Returns the room being edited.
     *
     * @return the room
     */
    public Room getRoom() {
        return room.get();
    }

    /**
     * Observable current room (changes on New/Open).
     *
     * @return the property
     */
    public ReadOnlyObjectProperty<Room> roomProperty() {
        return room;
    }

    /**
     * Returns the undo/redo history.
     *
     * @return the history
     */
    public CommandHistory getHistory() {
        return history;
    }

    /**
     * Executes an edit through the history and, if it succeeds, refreshes analysis and listeners.
     *
     * @param command the edit
     * @return {@code true} if it was applied
     */
    public boolean execute(Command command) {
        boolean applied = history.execute(command);
        if (applied) {
            markChanged();
        }
        return applied;
    }

    /**
     * Undoes the last edit.
     *
     * @return {@code true} if something was undone
     */
    public boolean undo() {
        boolean done = history.undo();
        if (done) {
            markChanged();
        }
        return done;
    }

    /**
     * Redoes the last undone edit.
     *
     * @return {@code true} if something was redone
     */
    public boolean redo() {
        boolean done = history.redo();
        if (done) {
            markChanged();
        }
        return done;
    }

    /**
     * Records a change made outside the command history (for example the budget), re-runs the
     * analysis and notifies listeners.
     */
    public void markChanged() {
        dirty.set(true);
        if (selectedId.get() != null && getRoom().findById(selectedId.get()).isEmpty()) {
            selectedId.set(null);
        }
        analyze();
        revision.set(revision.get() + 1);
    }

    /**
     * Replaces the room (New / Open): clears history, selection and highlights.
     *
     * @param newRoom the new room
     * @param file    the file it came from, or {@code null} if unsaved
     */
    public void replaceRoom(Room newRoom, Path file) {
        history.clear();
        selectedId.set(null);
        highlightedIds.set(Set.of());
        room.set(Objects.requireNonNull(newRoom));
        currentFile.set(file);
        dirty.set(false);
        analyze();
        revision.set(revision.get() + 1);
    }

    /**
     * Records a successful save.
     *
     * @param file where the room was saved
     */
    public void markSaved(Path file) {
        currentFile.set(file);
        dirty.set(false);
        revision.set(revision.get() + 1);
    }

    /**
     * Re-runs the analyzer on the current room.
     *
     * @return the new result
     */
    public AnalysisResult analyze() {
        AnalysisResult result = analyzer.analyze(getRoom());
        analysis.set(result);
        return result;
    }

    /**
     * Returns the latest analysis result.
     *
     * @return the result
     */
    public AnalysisResult getAnalysis() {
        return analysis.get();
    }

    /**
     * Observable latest analysis result.
     *
     * @return the property
     */
    public ReadOnlyObjectProperty<AnalysisResult> analysisProperty() {
        return analysis;
    }

    /**
     * Turns Feng Shui rules on or off and re-analyzes.
     *
     * @param enabled {@code true} to include Feng Shui rules
     */
    public void setFengShuiEnabled(boolean enabled) {
        analyzer.setFengShuiEnabled(enabled);
        analyze();
        revision.set(revision.get() + 1);
    }

    /**
     * Tells whether Feng Shui rules are evaluated.
     *
     * @return {@code true} if Feng Shui mode is on
     */
    public boolean isFengShuiEnabled() {
        return analyzer.isFengShuiEnabled();
    }

    /**
     * Selects an object.
     *
     * @param id the object id, or {@code null} to clear the selection
     */
    public void select(String id) {
        selectedId.set(id);
    }

    /**
     * Returns the selected object id.
     *
     * @return the id, or {@code null}
     */
    public String getSelectedId() {
        return selectedId.get();
    }

    /**
     * Observable selected object id.
     *
     * @return the property
     */
    public ReadOnlyObjectProperty<String> selectedIdProperty() {
        return selectedId;
    }

    /**
     * Returns the selected object, if it is still in the room.
     *
     * @return the object, or empty
     */
    public Optional<RoomObject> getSelectedObject() {
        String id = selectedId.get();
        return id == null ? Optional.empty() : getRoom().findById(id);
    }

    /**
     * Sets the objects highlighted because the user picked an issue.
     *
     * @param ids the ids to highlight (empty to clear)
     */
    public void setHighlightedIds(Set<String> ids) {
        highlightedIds.set(Set.copyOf(ids));
    }

    /**
     * Observable highlighted ids.
     *
     * @return the property
     */
    public ReadOnlyObjectProperty<Set<String>> highlightedIdsProperty() {
        return highlightedIds;
    }

    /**
     * Returns the file the room was loaded from or saved to.
     *
     * @return the path, or {@code null} if never saved
     */
    public Path getCurrentFile() {
        return currentFile.get();
    }

    /**
     * Tells whether there are unsaved changes.
     *
     * @return {@code true} if dirty
     */
    public boolean isDirty() {
        return dirty.get();
    }

    /**
     * Observable unsaved-changes flag.
     *
     * @return the property
     */
    public ReadOnlyBooleanProperty dirtyProperty() {
        return dirty;
    }

    /**
     * Observable change counter, increased after every change to the room or settings.
     *
     * @return the property
     */
    public ReadOnlyIntegerProperty revisionProperty() {
        return revision;
    }
}
