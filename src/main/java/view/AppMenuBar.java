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

    /** @return File &gt; New Room */
    public MenuItem getNewRoom() {
        return newRoom;
    }

    /** @return File &gt; Open JSON */
    public MenuItem getOpen() {
        return open;
    }

    /** @return File &gt; Save JSON */
    public MenuItem getSave() {
        return save;
    }

    /** @return File &gt; Save JSON As */
    public MenuItem getSaveAs() {
        return saveAs;
    }

    /** @return File &gt; Export PNG */
    public MenuItem getExportPng() {
        return exportPng;
    }

    /** @return File &gt; Exit */
    public MenuItem getExit() {
        return exit;
    }

    /** @return Edit &gt; Undo */
    public MenuItem getUndo() {
        return undo;
    }

    /** @return Edit &gt; Redo */
    public MenuItem getRedo() {
        return redo;
    }

    /** @return Edit &gt; Rotate 90° */
    public MenuItem getRotateItem() {
        return rotate;
    }

    /** @return Edit &gt; Delete Selected */
    public MenuItem getDelete() {
        return delete;
    }

    /** @return Edit &gt; Clear Room */
    public MenuItem getClearRoom() {
        return clearRoom;
    }

    /** @return View &gt; Show Grid */
    public CheckMenuItem getShowGrid() {
        return showGrid;
    }

    /** @return View &gt; Feng Shui Overlay */
    public CheckMenuItem getFengShuiOverlay() {
        return fengShuiOverlay;
    }

    /** @return View &gt; Reset Zoom */
    public MenuItem getResetZoom() {
        return resetZoom;
    }

    /** @return Help &gt; Controls &amp; Shortcuts */
    public MenuItem getControls() {
        return controls;
    }

    /** @return Help &gt; About */
    public MenuItem getAbout() {
        return about;
    }
}
