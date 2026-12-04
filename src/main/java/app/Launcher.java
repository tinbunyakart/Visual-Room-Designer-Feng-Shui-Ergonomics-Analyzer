package app;

/**
 * Entry point of the runnable fat JAR.
 *
 * <p>This class intentionally does <em>not</em> extend {@link javafx.application.Application}.
 * When the main class of a JAR extends {@code Application} and JavaFX is loaded from the
 * classpath (not the module path), the Java launcher aborts with
 * "JavaFX runtime components are missing". Delegating from a plain class avoids that check.</p>
 */
public final class Launcher {

    /** Prevents instantiation; this class only provides {@link #main(String[])}. */
    private Launcher() {
    }

    /**
     * Starts the JavaFX application.
     *
     * @param args command-line arguments forwarded to {@link MainApplication}
     */
    public static void main(String[] args) {
        MainApplication.main(args);
    }
}
