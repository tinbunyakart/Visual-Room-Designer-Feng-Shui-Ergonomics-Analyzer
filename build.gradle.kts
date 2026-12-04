import java.util.zip.ZipFile

plugins {
    java
    application
    id("com.gradleup.shadow") version "9.6.1"
}

group = "progmeth_2026_1"
version = "1.0-SNAPSHOT"

/** Fully qualified name of the fat-JAR entry point (must NOT extend javafx.application.Application). */
val launcherClass = "app.Launcher"

val javafxVersion = "25.0.4"
val javafxModules = listOf("base", "graphics", "controls", "swing")
/** Native classifiers bundled into the fat JAR so it runs on Apple Silicon, Intel Macs and Windows. */
val javafxPlatforms = listOf("mac-aarch64", "mac", "win")

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    for (module in javafxModules) {
        for (platform in javafxPlatforms) {
            implementation("org.openjfx:javafx-$module:$javafxVersion:$platform")
        }
    }
    implementation("com.google.code.gson:gson:2.15.0")

    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = launcherClass
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:unchecked", "-Xlint:deprecation"))
}

tasks.test {
    useJUnitPlatform()
}

tasks.javadoc {
    val opts = options as StandardJavadocDocletOptions
    opts.encoding = "UTF-8"
    opts.docEncoding = "UTF-8"
    opts.charSet = "UTF-8"
    opts.windowTitle = "Visual Room Designer API"
    opts.docTitle = "Visual Room Designer + Feng Shui &amp; Ergonomics Analyzer API"
    opts.memberLevel = JavadocMemberLevel.PROTECTED
    opts.addStringOption("Xdoclint:all,-missing", "-quiet")
}

/*
 * The `mac` and `mac-aarch64` JavaFX jars both ship their native libraries at the jar root
 * under identical names (e.g. libglass.dylib), so a naive fat JAR keeps only one architecture.
 * This task merges each pair into a universal (x86_64 + arm64) dylib with `lipo`.
 * If `lipo` is unavailable (e.g. building on Windows), it falls back to the Apple Silicon build.
 */
val universalMacNatives = tasks.register("universalMacNatives") {
    group = "build"
    description = "Merges JavaFX mac and mac-aarch64 native libraries into universal dylibs."

    val runtimeJars = configurations.runtimeClasspath
    val outputDir = layout.buildDirectory.dir("universal-mac-natives")
    val workDir = layout.buildDirectory.dir("tmp/universal-mac-natives")
    inputs.files(runtimeJars)
    outputs.dir(outputDir)

    doLast {
        val out = outputDir.get().asFile.apply { deleteRecursively(); mkdirs() }
        val work = workDir.get().asFile.apply { deleteRecursively(); mkdirs() }

        fun extractDylibs(jarSuffix: String, target: File): Map<String, File> {
            target.mkdirs()
            val result = mutableMapOf<String, File>()
            runtimeJars.get().files.filter { it.name.endsWith(jarSuffix) }.forEach { jar ->
                ZipFile(jar).use { zip ->
                    zip.entries().asSequence()
                        .filter { !it.isDirectory && !it.name.contains('/') && it.name.endsWith(".dylib") }
                        .forEach { entry ->
                            val file = File(target, entry.name)
                            zip.getInputStream(entry).use { input -> file.outputStream().use { input.copyTo(it) } }
                            result[entry.name] = file
                        }
                }
            }
            return result
        }

        val intel = extractDylibs("-mac.jar", File(work, "x86_64"))
        val arm = extractDylibs("-mac-aarch64.jar", File(work, "arm64"))

        fun lipoCreate(a: File, b: File, dest: File): Boolean = try {
            val process = ProcessBuilder("lipo", "-create", a.path, b.path, "-output", dest.path)
                .redirectErrorStream(true).start()
            process.inputStream.readAllBytes()
            process.waitFor() == 0
        } catch (e: java.io.IOException) {
            false
        }

        for (name in (intel.keys + arm.keys).sorted()) {
            val dest = File(out, name)
            val armLib = arm[name]
            val intelLib = intel[name]
            if (armLib != null && intelLib != null && lipoCreate(intelLib, armLib, dest)) continue
            logger.warn("universalMacNatives: lipo unavailable for $name; bundling a single architecture.")
            (armLib ?: intelLib)!!.copyTo(dest, overwrite = true)
        }
    }
}

tasks.shadowJar {
    archiveBaseName = "VisualRoomDesigner"
    archiveClassifier = ""
    archiveVersion = ""
    // Universal dylibs are added first; with EXCLUDE the first copy of each path wins,
    // so the single-architecture copies from the dependency jars are dropped.
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(universalMacNatives)
    exclude("module-info.class", "META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
    manifest {
        attributes(
            "Main-Class" to launcherClass,
            "Enable-Native-Access" to "ALL-UNNAMED",
        )
    }
}

// The plain (thin) jar is not runnable on its own; the shadow jar is the deliverable.
tasks.jar {
    archiveClassifier = "thin"
}
