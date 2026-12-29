package lizard_core;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigDefaults {
    private ConfigDefaults() {}

    public static void write() {
        if (ModList.get().isLoaded("oreganized_plumbum"))
            writeIfMissing("oreganized-common.toml", "[lead]\n\tcauldronLeadMelting = false\n");
    }

    private static void writeIfMissing(String name, String content) {
        Path file = FMLPaths.CONFIGDIR.get().resolve(name);
        if (Files.exists(file)) return;
        try {
            Files.writeString(file, content);
        } catch (IOException ignored) {
        }
    }
}
