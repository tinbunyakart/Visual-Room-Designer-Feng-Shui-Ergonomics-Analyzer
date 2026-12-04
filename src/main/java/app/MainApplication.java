package app;

import java.net.URL;

import controller.EditorSession;
import controller.MainController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Room;
import view.Dialogs;
import view.MainView;

/**
 * JavaFX application class: creates the editor session, the main view and the main controller,
 * loads the stylesheet from the classpath, and shows the window.
 */
public class MainApplication extends Application {

    /** Title shown in the main window's title bar before a file is opened. */
    public static final String APP_TITLE = "Visual Room Designer + Feng Shui & Ergonomics Analyzer";

    /** Classpath location of the application stylesheet. */
    public static final String STYLESHEET_PATH = "/styles/app.css";

    /** Default room width for a new session (cm), a typical dorm room. */
    public static final double DEFAULT_ROOM_WIDTH = 400;
    /** Default room depth for a new session (cm). */
    public static final double DEFAULT_ROOM_HEIGHT = 350;
    /** Default furniture budget (THB). */
    public static final double DEFAULT_BUDGET = 30_000;

    private static final double INITIAL_WIDTH = 1400;
    private static final double INITIAL_HEIGHT = 880;
    private static final double MIN_WIDTH = 1100;
    private static final double MIN_HEIGHT = 680;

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
     * Builds the UI and shows the primary stage.
     *
     * @param primaryStage the primary stage supplied by the JavaFX runtime
     */
    @Override
    public void start(Stage primaryStage) {
        URL stylesheetUrl = getClass().getResource(STYLESHEET_PATH);
        String stylesheet = stylesheetUrl == null ? null : stylesheetUrl.toExternalForm();

        EditorSession session = new EditorSession(new Room(DEFAULT_ROOM_WIDTH, DEFAULT_ROOM_HEIGHT, DEFAULT_BUDGET));
        MainView view = new MainView();
        Scene scene = new Scene(view, INITIAL_WIDTH, INITIAL_HEIGHT);
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet);
        }
        MainController controller = new MainController(primaryStage, view, session, new Dialogs(primaryStage, stylesheet));

        primaryStage.setTitle(APP_TITLE);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(MIN_WIDTH);
        primaryStage.setMinHeight(MIN_HEIGHT);
        controller.start();
        primaryStage.show();
        controller.fitZoomLater();
    }
}
