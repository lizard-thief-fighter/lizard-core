package lizard_core;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.toml.TomlParser;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public final class Features {
    public static final String FILE = "lizard_core.toml";
    public static final String SECTION = "features";

    static final Map<String, String> DESCRIPTIONS = new LinkedHashMap<>();

    static {
        DESCRIPTIONS.put("broken_items", "Damageable items stop at 0 durability as \"Broken\" instead of breaking, and can be repaired.");
        DESCRIPTIONS.put("torchflower_light", "Torchflowers and potted torchflowers give off light.");
        DESCRIPTIONS.put("azalea_no_tree", "Bone meal doesn't grow azaleas into trees.");
        DESCRIPTIONS.put("sunlit_leaves", "No daytime monster spawns under #lizard_core:sunlit_leaves canopies.");
        DESCRIPTIONS.put("no_advancements", "Drops every advancement outside the lizard_core namespace.");
        DESCRIPTIONS.put("no_recipe_book", "Turns off recipe unlocks and recipe book tracking.");
        DESCRIPTIONS.put("fast_locate", "Parallel /locate, structure locating and map biome previews.");
        DESCRIPTIONS.put("climate_cache", "Caches climate samples for repeated lookups.");
        DESCRIPTIONS.put("no_stronghold_portal_room", "Strongholds generate without the End portal room.");
        DESCRIPTIONS.put("food_groups", "One food per group (#lizard_core:food_groups/*) while digesting. Needs Melancholic Hunger.");
        DESCRIPTIONS.put("smithing_tooltip_cleanup", "Hides the \"Applies to\" lines on smithing templates.");
        DESCRIPTIONS.put("sleep_tips", "Shows tips in bed instead of chat.");
        DESCRIPTIONS.put("settings_screen", "Replaces the options screen with a single settings screen.");
        DESCRIPTIONS.put("default_options", "Copies config/lizard_core/defaultoptions.txt to options.txt on first launch.");
        DESCRIPTIONS.put("leak_fixes", "Fixes memory leaks in LambDynamicLights, No Man's Land and ModernFix.");
    }

    private static Map<String, Boolean> early;

    private Features() {}

    public static synchronized boolean on(String key) {
        if (early == null) early = readEarly();
        return early.getOrDefault(key, true);
    }

    private static Map<String, Boolean> readEarly() {
        Map<String, Boolean> out = new LinkedHashMap<>();
        Path dir = FMLPaths.CONFIGDIR.get();
        Path toml = dir.resolve(FILE);
        if (Files.isRegularFile(toml)) {
            try (Reader r = Files.newBufferedReader(toml)) {
                Config section = new TomlParser().parse(r).get(SECTION);
                if (section != null) {
                    for (String k : DESCRIPTIONS.keySet()) {
                        if (section.get(k) instanceof Boolean v) out.put(k, v);
                    }
                }
            } catch (Exception ignored) {
            }
            return out;
        }
        Path legacy = dir.resolve("lizard_core.properties");
        if (Files.isRegularFile(legacy)) {
            Properties p = new Properties();
            try (Reader r = Files.newBufferedReader(legacy)) {
                p.load(r);
            } catch (IOException ignored) {
            }
            for (String k : DESCRIPTIONS.keySet()) {
                String v = p.getProperty(k);
                if (v != null) out.put(k, Boolean.parseBoolean(v.trim()));
            }
            writeToml(toml, out);
        }
        return out;
    }

    private static void writeToml(Path toml, Map<String, Boolean> values) {
        StringBuilder sb = new StringBuilder("[").append(SECTION).append("]\n");
        DESCRIPTIONS.keySet().forEach(k -> sb.append(k).append(" = ").append(values.getOrDefault(k, true)).append('\n'));
        try {
            Files.createDirectories(toml.getParent());
            Files.writeString(toml, sb.toString());
        } catch (IOException ignored) {
        }
    }
}
