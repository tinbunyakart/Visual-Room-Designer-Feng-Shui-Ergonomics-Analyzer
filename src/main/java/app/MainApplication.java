package app;

import java.net.URL;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * JavaFX application class that builds and shows the main window.
 *
 * <p>Phase 1 shows a placeholder window only; later phases replace the center content
 * with the room canvas, toolbars and analysis panels.</p>
 */
public class MainApplication extends Application {

    /** Title shown in the main window's title bar. */
    public static final String APP_TITLE = "Visual Room Designer + Feng Shui & Ergonomics Analyzer";

    /** Initial window width in pixels. */
    private static final double INITIAL_WIDTH = 1200;

    /** Initial window height in pixels. */
    private static final double INITIAL_HEIGHT = 800;

    /** Classpath location of the application stylesheet. */
    private static final String STYLESHEET_PATH = "/css/style.css";

    /**
     * Creates the application. Called by the JavaFX runtime; do not call directly.
     */
    public MainApplication() {
        super();
    }

    /**
     * Launches the JavaFX runtime and this application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Builds the main scene and shows the primary stage.
     *
     * @param primaryStage the primary stage supplied by the JavaFX runtime
     */
    @Override
    public void start(Stage primaryStage) {
        Label placeholder = new Label(APP_TITLE);
        placeholder.getStyleClass().add("placeholder-label");

        BorderPane root = new BorderPane(placeholder);
        BorderPane.setAlignment(placeholder, Pos.CENTER);

        Scene scene = new Scene(root, INITIAL_WIDTH, INITIAL_HEIGHT);
        URL stylesheet = getClass().getResource(STYLESHEET_PATH);
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }

        primaryStage.setTitle(APP_TITLE);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
