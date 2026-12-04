package app;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Enforces the architecture rule that the {@code model}, {@code logic} and {@code util} packages are
 * pure Java with no JavaFX dependency, so they stay testable without the JavaFX toolkit.
 */
class ArchitectureTest {

    /** Root of the main Java source set, relative to the Gradle project directory. */
    private static final Path MAIN_SOURCES = Path.of("src", "main", "java");

    @ParameterizedTest
    @ValueSource(strings = {"model", "logic", "util"})
    void packageHasNoJavaFxImports(String packageName) throws IOException {
        Path packageDir = MAIN_SOURCES.resolve(packageName);
        assertTrue(Files.isDirectory(packageDir), "Missing package directory: " + packageDir);

        List<Path> offenders;
        try (Stream<Path> files = Files.walk(packageDir)) {
            offenders = files
                    .filter(path -> path.toString().endsWith(".java"))
                    .filter(ArchitectureTest::referencesJavaFx)
                    .toList();
        }
        assertTrue(offenders.isEmpty(), "JavaFX must not be used in '" + packageName + "': " + offenders);
    }

    private static boolean referencesJavaFx(Path file) {
        try {
            return Files.readString(file).contains("javafx.");
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file, e);
        }
    }
}
