package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import model.FloorLamp;

/**
 * Draws a floor lamp from above: a soft, translucent warm-yellow glow spilling around the base,
 * a round dark base, and a cream lamp shade with a bright bulb at its center. The full illumination
 * radius is shown as a ring by the canvas while the lamp is selected.
 */
public class FloorLampRenderer implements ObjectRenderer<FloorLamp> {

    private static final Color GLOW_CORE = Color.web("#ffd166", 0.45);
    private static final Color GLOW_EDGE = Color.web("#ffd166", 0.0);
    private static final Color BASE = Color.web("#57534e");
    private static final Color SHADE = Color.web("#fff3c4");
    private static final Color SHADE_RIM = Color.web("#d4a017");
    private static final Color BULB = Color.web("#ffb703");
    /** How far the decorative glow reaches, relative to the base radius. */
    private static final double GLOW_FACTOR = 1.6;

    /**
     * Creates a stateless floor lamp renderer.
     */
    public FloorLampRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, FloorLamp lamp, double w, double h) {
        double r = Math.min(w, h) / 2;
        double glow = r * GLOW_FACTOR;
        gc.setFill(new RadialGradient(0, 0, 0, 0, glow, false, CycleMethod.NO_CYCLE,
                new Stop(0, GLOW_CORE), new Stop(1, GLOW_EDGE)));
        gc.fillOval(-glow, -glow, glow * 2, glow * 2);

        gc.setFill(BASE);
        gc.fillOval(-r * 0.9, -r * 0.9, r * 1.8, r * 1.8);
        gc.setFill(SHADE);
        gc.fillOval(-r * 0.72, -r * 0.72, r * 1.44, r * 1.44);
        gc.setStroke(SHADE_RIM);
        gc.setLineWidth(1.5);
        gc.strokeOval(-r * 0.72, -r * 0.72, r * 1.44, r * 1.44);
        gc.strokeOval(-r * 0.45, -r * 0.45, r * 0.9, r * 0.9);
        gc.setFill(BULB);
        gc.fillOval(-r * 0.2, -r * 0.2, r * 0.4, r * 0.4);
    }
}
