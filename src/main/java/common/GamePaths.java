package common;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Keeps runtime state out of the source tree and static assets on the classpath. */
public final class GamePaths {
    private GamePaths() {}

    public static String state(String relative) {
        String configured = System.getProperty("gwent.dataDir");
        if (configured == null || configured.isBlank()) configured = System.getenv("GWENT_DATA_DIR");
        Path root = Path.of(configured == null || configured.isBlank() ? "data" : configured)
                        .toAbsolutePath().normalize();
        try {
            Files.createDirectories(root.resolve("Players"));
            Files.createDirectories(root.resolve("Games"));
            initialize(root.resolve("random.json"), "{\"randoms\":[]}");
            initialize(root.resolve("champions.json"), "{\"champions\":[]}");
            initialize(root.resolve("stay.json"), "{\"stay\":false,\"username\":\"\"}");
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot initialize game data directory " + root, error);
        }
        Path result = root.resolve(relative).normalize();
        if (!result.startsWith(root)) throw new IllegalArgumentException("State path leaves data directory");
        return result + (relative.endsWith("/") ? java.io.File.separator : "");
    }

    private static void initialize(Path file, String content) throws IOException {
        try {
            Files.writeString(file, content, StandardOpenOption.CREATE_NEW);
        } catch (FileAlreadyExistsException ignored) {
            // Preserve all existing data, including an explicitly configured data directory.
        }
    }

    public static String asset(String relative) {
        URL resource = GamePaths.class.getClassLoader().getResource(relative);
        if (resource != null && resource.getProtocol().equals("file")) {
            try {
                return Path.of(resource.toURI()).toString();
            } catch (URISyntaxException error) {
                throw new IllegalArgumentException("Invalid resource path", error);
            }
        }
        // GUI assets are also accessed by legacy file URLs: run from the project root.
        return Path.of("src/main/resources").resolve(relative).toString();
    }
}
