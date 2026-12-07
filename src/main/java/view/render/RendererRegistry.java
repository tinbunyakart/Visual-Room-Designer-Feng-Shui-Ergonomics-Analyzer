package view.render;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.AirPurifier;
import model.Bed;
import model.Bookshelf;
import model.Chair;
import model.CoffeeTable;
import model.Desk;
import model.DiningTable;
import model.Door;
import model.FloorLamp;
import model.Mirror;
import model.Nightstand;
import model.Plant;
import model.RoomObject;
import model.Rug;
import model.ShoeRack;
import model.Sofa;
import model.TVStand;
import model.VanityTable;
import model.Wardrobe;
import model.Window;

/**
 * Maps each {@link RoomObject} class to its {@link ObjectRenderer}. Lookup walks up the class
 * hierarchy, so a new subclass can reuse its parent's renderer, and unknown types fall back to a
 * plain box. Adding a new furniture type means registering one new renderer; the canvas does not change.
 */
public class RendererRegistry {

    private static final ObjectRenderer<RoomObject> FALLBACK = (gc, object, w, h) -> {
        gc.setFill(Color.web("#dfe4ea"));
        gc.fillRect(-w / 2, -h / 2, w, h);
        gc.setStroke(Color.web("#7f8c99"));
        gc.setLineWidth(1.2);
        gc.strokeRect(-w / 2, -h / 2, w, h);
    };

    private final Map<Class<?>, ObjectRenderer<?>> renderers = new HashMap<>();

    /**
     * Creates an empty registry; use {@link #createDefault()} for one with every built-in renderer.
     */
    public RendererRegistry() {
        super();
    }

    /**
     * Creates a registry with a renderer for every built-in object type.
     *
     * @return the populated registry
     */
    public static RendererRegistry createDefault() {
        RendererRegistry registry = new RendererRegistry();
        registry.register(Bed.class, new BedRenderer());
        registry.register(Desk.class, new DeskRenderer());
        registry.register(Wardrobe.class, new WardrobeRenderer());
        registry.register(Sofa.class, new SofaRenderer());
        registry.register(Chair.class, new ChairRenderer());
        registry.register(Nightstand.class, new NightstandRenderer());
        registry.register(Bookshelf.class, new BookshelfRenderer());
        registry.register(TVStand.class, new TVStandRenderer());
        registry.register(CoffeeTable.class, new CoffeeTableRenderer());
        registry.register(DiningTable.class, new DiningTableRenderer());
        registry.register(Mirror.class, new MirrorRenderer());
        registry.register(Plant.class, new PlantRenderer());
        registry.register(Rug.class, new RugRenderer());
        registry.register(VanityTable.class, new VanityTableRenderer());
        registry.register(ShoeRack.class, new ShoeRackRenderer());
        registry.register(FloorLamp.class, new FloorLampRenderer());
        registry.register(AirPurifier.class, new AirPurifierRenderer());
        registry.register(Door.class, new DoorRenderer());
        registry.register(Window.class, new WindowRenderer());
        return registry;
    }

    /**
     * Registers (or replaces) the renderer for a type.
     *
     * @param type     the object class
     * @param renderer the renderer
     * @param <T>      the object type
     */
    public <T extends RoomObject> void register(Class<T> type, ObjectRenderer<? super T> renderer) {
        renderers.put(Objects.requireNonNull(type), Objects.requireNonNull(renderer));
    }

    /**
     * Draws an object with the renderer registered for its class (or the nearest superclass).
     *
     * @param gc     the graphics context, already translated and rotated
     * @param object the object
     * @param w      unrotated width in pixels
     * @param h      unrotated height in pixels
     */
    @SuppressWarnings("unchecked")
    public void render(GraphicsContext gc, RoomObject object, double w, double h) {
        ObjectRenderer<RoomObject> renderer = FALLBACK;
        for (Class<?> c = object.getClass(); c != null; c = c.getSuperclass()) {
            ObjectRenderer<?> found = renderers.get(c);
            if (found != null) {
                renderer = (ObjectRenderer<RoomObject>) found;
                break;
            }
        }
        gc.save();
        renderer.render(gc, object, w, h);
        gc.restore();
    }
}
