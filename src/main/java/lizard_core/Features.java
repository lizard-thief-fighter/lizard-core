package lizard_core;

import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.Set;

public final class Features {
    public static final List<String> KEYS = List.of(
            "broken_items",
            "torchflower_light",
            "azalea_no_tree",
            "sunlit_leaves",
            "no_advancements",
            "no_recipe_book",
            "fast_locate",
            "climate_cache",
            "no_stronghold_portal_room",
            "base_stone",
            "world_modifiers",
            "quills",
            "food_groups",
            "smithing_tooltip_cleanup",
            "sleep_tips",
            "unmineable_sparks",
            "settings_screen",
            "default_options",
            "leak_fixes",
            "espresso_packs");

    private static final Set<String> OFF_BY_DEFAULT = Set.of("espresso_packs");

    private static Properties props;

    private Features() {}

    public static synchronized boolean on(String key) {
        if (props == null) load();
        return Boolean.parseBoolean(props.getProperty(key, defaultValue(key)).trim());
    }

    private static String defaultValue(String key) {
        return OFF_BY_DEFAULT.contains(key) ? "false" : "true";
    }

    private static void load() {
        props = new Properties();
        Path file = FMLPaths.CONFIGDIR.get().resolve("lizard_core.properties");
        try {
            if (Files.exists(file)) {
                try (Reader r = Files.newBufferedReader(file)) {
                    props.load(r);
                }
            }
            if (!props.keySet().containsAll(KEYS)) {
                StringBuilder sb = new StringBuilder();
                for (String k : KEYS) {
                    props.putIfAbsent(k, defaultValue(k));
                    sb.append(k).append('=').append(props.getProperty(k)).append('\n');
                }
                Files.createDirectories(file.getParent());
                Files.writeString(file, sb.toString());
            }
        } catch (IOException e) {
            throw new UncheckedIOException("lizard_core: cant read " + file, e);
        }
    }
}
