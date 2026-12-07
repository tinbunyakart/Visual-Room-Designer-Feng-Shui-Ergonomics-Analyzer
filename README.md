# Visual Room Designer

A 2D interior layout and room analysis application built with Java 25 and JavaFX. You design a room to scale on a snap-to-grid floor plan, drag and rotate furniture, doors and windows, and track the total cost against a budget. A built-in analyzer checks the layout against ergonomics and optional Feng Shui rules and gives it a live score from 0 to 100, with a suggested fix for each problem.

Final project for Programming Methodology I (2110215), Chulalongkorn University. Full write-up: [Visual Room Designer Report.pdf](Visual%20Room%20Designer%20Report.pdf) · UML diagrams: [see below](#uml-diagrams) · Javadoc: [tinbunyakart.github.io/Visual-Room-Designer-Feng-Shui-Ergonomics-Analyzer](https://tinbunyakart.github.io/Visual-Room-Designer-Feng-Shui-Ergonomics-Analyzer/)

## How to Use

1. Start the app. It opens a 400 x 350 cm room with a budget of 30,000. Use **File > New Room...** to set a different width, depth (100 to 3000 cm) and budget.
2. Pick an item from the palette on the left. Click a tile to add it, or drag it onto the room. Doors and windows snap to the nearest wall.
3. Drag items to move them and press `R` to rotate. Change the name, width, depth and price in the inspector on the right. Every edit can be undone.
4. Turn on **Feng Shui mode** in the toolbar to include the Feng Shui rules. The score and issue list update after every edit.
5. Click an issue in the analysis panel to highlight the objects involved, then follow its "Fix:" recommendation.
6. Save the plan with **File > Save JSON**, reopen it with **File > Open JSON...**, or save an image with **File > Export PNG...**.

Items snap to the grid while you drag. Overlapping or out-of-bounds objects are highlighted in red right away.

## Controls

| Key / Input | Action |
|---|---|
| Left click | Select an object (click empty floor to deselect) |
| Drag object | Move it (snaps to the grid when Snap to grid is on) |
| Click or drag palette tile | Add a new object to the room |
| `R` | Rotate the selected object 90 degrees |
| `Delete` / `Backspace` | Delete the selected object |
| Arrow keys | Nudge the selected object one grid step |
| `Shift` + arrow keys | Nudge the selected object 1 cm |
| `Esc` | Clear the selection |
| `Ctrl/Cmd + Z` | Undo |
| `Ctrl/Cmd + Shift + Z` | Redo |
| `Ctrl/Cmd + N` / `O` / `S` | New room / Open JSON / Save JSON |
| `Ctrl/Cmd + Shift + S` | Save JSON As |
| `Ctrl/Cmd + E` | Export PNG |
| `Ctrl/Cmd` + scroll wheel | Zoom in or out |
| Zoom slider / Fit button | Set zoom (25% to 300%) / fit the room to the window |
| `Ctrl/Cmd + 0` | Reset zoom to fit |
| `F1` | Show the controls dialog |
| `Ctrl/Cmd + Q` | Exit |

Clicking an issue in the analysis panel outlines the affected objects on the canvas with an orange dashed border.

## Furniture & Room Objects

| Item | What it does |
|---|---|
| `Door` | Mounted on a wall. An inward-opening door's swing area must stay clear. |
| `Window` | Mounted on a wall. Lights a zone 250 cm deep plus 50 cm to each side; furniture may stand under it. |
| `Bed` | Has headboard and foot directions, used by the Feng Shui rules. |
| `Desk` | Needs light and 75 cm of seating space in front. A chair can be tucked under it. |
| `Wardrobe` | Its hinged doors need clear space in front (60 cm by default, editable). |
| `Sofa` | Has a seat count and needs 60 cm of leg room. |
| `Chair` | Easily movable. Can be tucked under a desk, dining table or vanity table. |
| `Nightstand` | Has drawers that need 35 cm to open. |
| `Bookshelf` | Has shelves and needs 50 cm of access space. |
| `TVStand` | Media console with a screen direction. |
| `CoffeeTable` | Low table with an oval or rectangular top. |
| `DiningTable` | Has a seat count and 75 cm of seating space; chairs can be tucked under it. |
| `Plant` | Decorative potted plant. |
| `Rug` | Walkable floor covering. Drawn underneath other items, and furniture can stand on it without a collision. |
| `Mirror` | Standing mirror. Its glass must not face a bed. |
| `VanityTable` | Dressing table with a built-in mirror (same Feng Shui check as `Mirror`) and 60 cm of seating space. |
| `FloorLamp` | Lights a 150 cm radius, so a desk far from any window can still count as well lit. |
| `AirPurifier` | Cleans a 250 cm radius and needs 20 cm of free space around it for air intake. |
| `ShoeRack` | Shoe storage with tiers. Should be near the door and away from the bed. |

## Analysis Rules

| Rule | What it checks |
|---|---|
| `CollisionRule` | Overlapping objects and objects outside the room (ERROR). Allowed overlaps such as a chair under a desk are skipped. |
| `WalkwayRule` | Front access space for each item, and passages narrower than 60 cm between fixed items (WARNING). |
| `DoorClearanceRule` | Furniture inside an inward door's swing area (ERROR, or WARNING for easily movable items). |
| `DeskLightingRule` | A desk must be lit by a window or a floor lamp. Also warns about a window directly behind (glare) or in front of (backlight) the user. |
| `AirPurifierRule` | Air purifier too close to a wall or blocked by furniture (WARNING); total coverage smaller than the floor area (INFO). |
| `ShoeRackPlacementRule` | Shoe rack closer than 50 cm to a bed, or more than 150 cm from the nearest door (WARNING). |
| `BudgetRule` | Total cost over budget (ERROR) or at 90% of it or more (INFO). A budget of 0 disables it. |
| `BedDoorFengShuiRule` | Feng Shui: bed foot pointing straight at a door, or headboard not against a wall (WARNING). |
| `MirrorBedFengShuiRule` | Feng Shui: any mirror (`Mirror` or `VanityTable`) facing a bed directly (WARNING). |

The score starts at 100. Each ERROR subtracts 25, each WARNING 10, and INFO messages subtract nothing. The two Feng Shui rules run only when Feng Shui mode is on.

## Run the Application

You only need Java 25. JavaFX is already bundled in the jar.

```
java -jar jar/VisualRoomDesigner.jar
```

The jar includes JavaFX libraries for macOS (Apple Silicon and Intel) and Windows, and runs from any folder.

## Build from Source

```
./gradlew clean shadowJar     # use gradlew.bat on Windows
```

The runnable jar is written to `build/libs/VisualRoomDesigner.jar`.

```
./gradlew run        # start the app from source
./gradlew test       # run the JUnit 5 tests
./gradlew javadoc    # generate the Javadoc HTML under build/
```

If no JDK 25 is installed, Gradle downloads one automatically.

## Project Structure

```
src/main/java/
├── app/
│   ├── Launcher.java            entry point of the fat jar
│   └── MainApplication.java     JavaFX Application, builds the window
├── model/                       pure Java domain objects
│   ├── RoomObject, Furniture, RoomStructure    abstract base classes
│   ├── Bed, Desk, Wardrobe, Sofa, Chair, Nightstand, Bookshelf, TVStand,
│   │   CoffeeTable, DiningTable, Mirror, Plant, Rug, VanityTable,
│   │   FloorLamp, AirPurifier, ShoeRack                furniture
│   ├── Door, Window                                    wall structures
│   ├── Rotatable, Collidable, Priceable, Reflective, LightSource   interfaces
│   ├── Room                     room size, budget and validated object list
│   ├── Rect, Direction          geometry helpers
│   ├── ObjectType               palette catalog and factories
│   └── RuleViolation, Severity, AnalysisResult        analysis results
├── logic/                       rules, analysis and commands
│   ├── RoomRule, RuleCategory, RoomAnalyzer
│   ├── CollisionRule, WalkwayRule, DoorClearanceRule, DeskLightingRule,
│   │   AirPurifierRule, ShoeRackPlacementRule, BudgetRule,
│   │   BedDoorFengShuiRule, MirrorBedFengShuiRule      analysis rules
│   ├── Command, RoomCommand, CommandHistory            undo/redo
│   ├── PlaceObjectCommand, DeleteObjectCommand, MoveObjectCommand,
│   │   RotateObjectCommand, ResizeObjectCommand, SetPlacementCommand,
│   │   RenameObjectCommand, SetPriceCommand, ClearRoomCommand
│   └── CollisionDetector, PlacementHelper, RoomMetrics, RuleText
├── util/
│   ├── RoomSerializer           JSON save/load with Gson
│   ├── RoomObjectTypeAdapter    polymorphic RoomObject adapter
│   └── GridSnapper              grid snapping
├── view/                        JavaFX UI components
│   ├── MainView, AppMenuBar, CanvasToolbar, PalettePanel, InspectorPanel,
│   │   StatusBar, ScoreIndicator, ViolationCell, NewRoomDialog, Dialogs, Controls
│   ├── RoomCanvasView           floor plan canvas, overlays and hit testing
│   └── render/                  one ObjectRenderer per object type, RendererRegistry, RenderUtils
└── controller/
    ├── EditorSession            shared observable editor state
    ├── MainController           menus, toolbar and shared actions
    ├── CanvasController         mouse, keyboard and drag-and-drop on the canvas
    ├── InspectorController      inspector edits and issue selection
    └── FileController           open, save and PNG export
```

`model`, `logic` and `util` have no JavaFX dependencies, so they can be tested on their own without starting the UI. `view` and `controller` handle rendering and user input.

## UML Diagrams

The class diagrams are split by package so each one stays readable. Each diagram has a PlantUML source (`.puml`) next to its rendered image (`.png`) in the [`UML/`](UML) folder.

| Diagram | Contents |
|---|---|
| [UML_MODEL_CORE_1](UML/UML_MODEL_CORE_1.png) | `RoomObject`, `Furniture`, `RoomStructure` and the `Rotatable`, `Collidable`, `Priceable` interfaces |
| [UML_MODEL_CORE_2](UML/UML_MODEL_CORE_2.png) | `Room`, `Rect`, `Door`, `Window` and `LightSource` |
| [UML_MODEL_CORE_3](UML/UML_MODEL_CORE_3.png) | `AnalysisResult`, `RuleViolation`, `Severity`, `Direction` and `ObjectType` |
| [UML_MODEL_FURNITURE_1](UML/UML_MODEL_FURNITURE_1.png) | `Bed`, `Desk`, `Wardrobe`, `Chair`, `Nightstand` |
| [UML_MODEL_FURNITURE_2](UML/UML_MODEL_FURNITURE_2.png) | `Sofa`, `Bookshelf`, `TVStand`, `CoffeeTable`, `DiningTable`, `Plant` |
| [UML_MODEL_FURNITURE_SPEC](UML/UML_MODEL_FURNITURE_SPEC.png) | `Mirror`, `VanityTable`, `Rug`, `FloorLamp`, `AirPurifier`, `ShoeRack` with `Reflective` and `LightSource` |
| [UML_LOGIC_CORE](UML/UML_LOGIC_CORE.png) | `RoomAnalyzer`, `RoomRule`, `RuleCategory`, `CollisionDetector`, `RoomMetrics`, `RuleText` |
| [UML_LOGIC_RULES_1](UML/UML_LOGIC_RULES_1.png) | `CollisionRule`, `WalkwayRule`, `DoorClearanceRule`, `DeskLightingRule`, `BudgetRule` |
| [UML_LOGIC_RULES_2](UML/UML_LOGIC_RULES_2.png) | `AirPurifierRule`, `ShoeRackPlacementRule`, `BedDoorFengShuiRule`, `MirrorBedFengShuiRule` |
| [UML_LOGIC_COMMAND_1](UML/UML_LOGIC_COMMAND_1.png) | `Command`, `RoomCommand`, `CommandHistory`, `PlaceObjectCommand`, `DeleteObjectCommand`, `ClearRoomCommand` |
| [UML_LOGIC_COMMAND_2](UML/UML_LOGIC_COMMAND_2.png) | Move, rotate, resize, placement, rename and price commands |
| [UML_VIEW_UI_1](UML/UML_VIEW_UI_1.png) | `MainView`, `AppMenuBar`, `CanvasToolbar`, `InspectorPanel`, dialogs and `Controls` |
| [UML_VIEW_UI_2](UML/UML_VIEW_UI_2.png) | `RoomCanvasView`, `PalettePanel`, `StatusBar`, `ScoreIndicator`, `ViolationCell` |
| [UML_VIEW_RENDER_1](UML/UML_VIEW_RENDER_1.png), [2](UML/UML_VIEW_RENDER_2.png), [3](UML/UML_VIEW_RENDER_3.png) | `ObjectRenderer`, the per-type renderers, `RendererRegistry` and `RenderUtils` |
| [UML_APP_CONTROLLER](UML/UML_APP_CONTROLLER.png) | `Launcher`, `MainApplication`, `EditorSession` and the four controllers |

## Design Notes

**Inheritance.** `RoomObject` is the abstract base of everything on the floor plan and holds the id, name, position, size and rotation. `Furniture` extends it with a validated price and overridable hooks such as `getRequiredFrontClearance()`, `isEasilyMovable()`, `isFloorCovering()` and `canTuckChairUnder()`. All 17 furniture classes inherit from it. `RoomStructure` is the other branch, for `Door` and `Window`. Structures belong on a wall and have no price, so the budget can never count them.

**Interface.** `Rotatable`, `Collidable` and `Priceable` describe capabilities shared by the object hierarchy. `RoomRule` is the contract every analysis rule implements. `Reflective` is implemented by `Mirror` and `VanityTable`, and `LightSource` by `Window` and `FloorLamp`. These are classes that share a capability but not a useful superclass. `Command` is the contract for every undoable edit.

**Polymorphism.** `RoomAnalyzer` holds a `List<RoomRule>` and calls `evaluate(room)` on each one without knowing its concrete class. `MirrorBedFengShuiRule` checks every `Reflective` object, and `DeskLightingRule` asks every artificial `LightSource` whether it lights a desk, so new types are covered without changing the rules. `Rug` answers `true` to `isFloorCovering()` and overrides `canOverlap()`, so the collision, walkway and door checks treat it as walkable without testing for its class. `Chair` and `Window` override `canOverlap()` in the same way.

**Encapsulation.** All fields are private. The geometry setters on `RoomObject` are package-private, so only `Room` can move, rotate or resize an object, and `Room` rejects any change that would leave the walls. Lists returned by `Room` and the analysis results are unmodifiable or copied.

**Undo/Redo & Serialization.** Every edit is a `Command` with `execute()` and `undo()`. `CommandHistory` keeps undo and redo stacks of up to 100 steps. `RoomSerializer` saves rooms as JSON with Gson. `RoomObjectTypeAdapter` writes a `type` field for each object and rebuilds the correct subclass through its public constructor, so loaded files go through the same validation as edits made in the app.

## Tests

The JUnit 5 suite has 28 test classes: `ArchitectureTest`, `AirPurifierRuleTest`, `BedDoorFengShuiRuleTest`, `BudgetRuleTest`, `CollisionDetectorTest`, `CollisionRuleTest`, `CommandHistoryTest`, `DeskLightingRuleTest`, `DoorClearanceRuleTest`, `EditCommandsTest`, `MirrorBedFengShuiRuleTest`, `PlacementHelperTest`, `RoomAnalyzerTest`, `RoomMetricsTest`, `RugBehaviorTest`, `ShoeRackPlacementRuleTest`, `WalkwayRuleTest`, `AnalysisResultTest`, `ApplianceFurnitureTest`, `DirectionTest`, `FurnitureTest`, `NewFurnitureTest`, `ObjectTypeTest`, `RectTest`, `RoomStructureTest`, `RoomTest`, `GridSnapperTest` and `RoomSerializerTest`. The `view` and `controller` classes are not unit-tested because they need the JavaFX runtime.

```
./gradlew test
```

*Final project for Programming Methodology I (2110215), Department of Computer Engineering, Chulalongkorn University.*
