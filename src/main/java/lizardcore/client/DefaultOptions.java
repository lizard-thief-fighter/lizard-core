package lizardcore.client;

import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DefaultOptions {
    private DefaultOptions() {}

    public static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("lizardcore").resolve("defaultoptions.txt");
    }

    public static void copyIfMissing(Path options) {
        Path source = file();
        if (Files.exists(options) || !Files.isRegularFile(source)) return;
        try {
            Files.copy(source, options);
        } catch (IOException ignored) {
        }
    }
}
