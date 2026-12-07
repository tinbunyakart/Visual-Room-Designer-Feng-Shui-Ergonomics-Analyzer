package view;

import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCombination;

/**
 * The application menu bar (File, Edit, View, Help). Items are exposed so the controller can
 * attach actions and enable or disable them.
 */
public class AppMenuBar extends MenuBar {

    private final MenuItem newRoom = item("New Room…", "Shortcut+N");
    private final MenuItem open = item("Open JSON…", "Shortcut+O");
    private final MenuItem save = item("Save JSON", "Shortcut+S");
    private final MenuItem saveAs = item("Save JSON As…", "Shortcut+Shift+S");
    private final MenuItem exportPng = item("Export PNG…", "Shortcut+E");
    private final MenuItem exit = item("Exit", "Shortcut+Q");

    private final MenuItem undo = item("Undo", "Shortcut+Z");
    private final MenuItem redo = item("Redo", "Shortcut+Shift+Z");
    private final MenuItem rotate = item("Rotate 90°  (R)", null);
    private final MenuItem delete = item("Delete Selected  (Del)", null);
    private final MenuItem clearRoom = item("Clear Room…", null);

    private final CheckMenuItem showGrid = new CheckMenuItem("Show Grid");
    private final CheckMenuItem fengShuiOverlay = new CheckMenuItem("Feng Shui Overlay");
    private final MenuItem resetZoom = item("Reset Zoom", "Shortcut+0");

    private final MenuItem controls = item("Controls & Shortcuts", "F1");
    private final MenuItem about = item("About", null);

    /**
     * Builds the menus.
     */
    public AppMenuBar() {
        showGrid.setSelected(true);
        showGrid.setAccelerator(KeyCombination.keyCombination("Shortcut+G"));
        fengShuiOverlay.setAccelerator(KeyCombination.keyCombination("Shortcut+F"));
        getMenus().addAll(
                new Menu("File", null, newRoom, open, save, saveAs, new SeparatorMenuItem(), exportPng,
                        new SeparatorMenuItem(), exit),
                new Menu("Edit", null, undo, redo, new SeparatorMenuItem(), rotate, delete,
                        new SeparatorMenuItem(), clearRoom),
                new Menu("View", null, showGrid, fengShuiOverlay, new SeparatorMenuItem(), resetZoom),
                new Menu("Help", null, controls, about));
    }

    private static MenuItem item(String text, String accelerator) {
        MenuItem item = new MenuItem(text);
        if (accelerator != null) {
            item.setAccelerator(KeyCombination.keyCombination(accelerator));
        }
        return item;
    }

    /**
     * Returns the File &gt; New Room menu item.
     *
     * @return the File &gt; New Room menu item
     */
    public MenuItem getNewRoom() {
        return newRoom;
    }

    /**
     * Returns the File &gt; Open JSON menu item.
     *
     * @return the File &gt; Open JSON menu item
     */
    public MenuItem getOpen() {
        return open;
    }

    /**
     * Returns the File &gt; Save JSON menu item.
     *
     * @return the File &gt; Save JSON menu item
     */
    public MenuItem getSave() {
        return save;
    }

    /**
     * Returns the File &gt; Save JSON As menu item.
     *
     * @return the File &gt; Save JSON As menu item
     */
    public MenuItem getSaveAs() {
        return saveAs;
    }

    /**
     * Returns the File &gt; Export PNG menu item.
     *
     * @return the File &gt; Export PNG menu item
     */
    public MenuItem getExportPng() {
        return exportPng;
    }

    /**
     * Returns the File &gt; Exit menu item.
     *
     * @return the File &gt; Exit menu item
     */
    public MenuItem getExit() {
        return exit;
    }

    /**
     * Returns the Edit &gt; Undo menu item.
     *
     * @return the Edit &gt; Undo menu item
     */
    public MenuItem getUndo() {
        return undo;
    }

    /**
     * Returns the Edit &gt; Redo menu item.
     *
     * @return the Edit &gt; Redo menu item
     */
    public MenuItem getRedo() {
        return redo;
    }

    /**
     * Returns the Edit &gt; Rotate 90° menu item.
     *
     * @return the Edit &gt; Rotate 90° menu item
     */
    public MenuItem getRotateItem() {
        return rotate;
    }

    /**
     * Returns the Edit &gt; Delete Selected menu item.
     *
     * @return the Edit &gt; Delete Selected menu item
     */
    public MenuItem getDelete() {
        return delete;
    }

    /**
     * Returns the Edit &gt; Clear Room menu item.
     *
     * @return the Edit &gt; Clear Room menu item
     */
    public MenuItem getClearRoom() {
        return clearRoom;
    }

    /**
     * Returns the View &gt; Show Grid menu item.
     *
     * @return the View &gt; Show Grid menu item
     */
    public CheckMenuItem getShowGrid() {
        return showGrid;
    }

    /**
     * Returns the View &gt; Feng Shui Overlay menu item.
     *
     * @return the View &gt; Feng Shui Overlay menu item
     */
    public CheckMenuItem getFengShuiOverlay() {
        return fengShuiOverlay;
    }

    /**
     * Returns the View &gt; Reset Zoom menu item.
     *
     * @return the View &gt; Reset Zoom menu item
     */
    public MenuItem getResetZoom() {
        return resetZoom;
    }

    /**
     * Returns the Help &gt; Controls &amp; Shortcuts menu item.
     *
     * @return the Help &gt; Controls &amp; Shortcuts menu item
     */
    public MenuItem getControls() {
        return controls;
    }

    /**
     * Returns the Help &gt; About menu item.
     *
     * @return the Help &gt; About menu item
     */
    public MenuItem getAbout() {
        return about;
    }
}
