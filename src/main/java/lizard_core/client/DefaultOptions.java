package lizard_core.client;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DefaultOptions {
    private DefaultOptions() {}

    public static void copyIfMissing(Path options) {
        if (Files.exists(options)) return;
        try (InputStream in = DefaultOptions.class.getResourceAsStream("/defaultoptions/options.txt")) {
            if (in != null) Files.copy(in, options);
        } catch (IOException ignored) {
        }
    }
}
