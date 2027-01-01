package lizardcore;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.io.ParsingMode;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;
import com.mojang.logging.LogUtils;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class Features {
    public static final String FILE = "lizardcore.toml";
    private static final String OLD_FILE = "lizard_core.toml";
    private static final String OLD_SECTION = "features";

    static final Map<String, String> DESCRIPTIONS = new LinkedHashMap<>();

    private static final Map<String, String> CATEGORY = new LinkedHashMap<>();
    private static final Set<String> HAS_SETTINGS = Set.of("parrying", "bow_draw", "arrow_damage", "projectile_speed", "sniping", "arrow_drops", "skeleton_rework", "pillager_rework", "spider_rework", "creeper_rework", "needs_tool", "layered_mining_level", "explosion_mining_level", "prospecting_kit", "tuning_fork", "no_fluid_climbing", "fall_damage", "workstation_swap", "renames", "spyglass");

    private static final Set<String> OFF_BY_DEFAULT = Set.of("strict_fuels");

    static {
        feature("combat", "parrying", "right click w/ #lizardcore:parry_melee / parry_missile weapon to block\nstun on parry, crit afterwards if timed well\nswords can parry arrows, taking the projectile");
        feature("combat", "full_hitboxes", "round up to whole blocks, at least 1x1x1\noverrides in the lizardcore:hitbox data map");

        feature("archery", "bow_draw", "bows need a minimum draw, aim gets worse the longer you hold");
        feature("archery", "arrow_damage", "no randomness");
        feature("archery", "projectile_speed", "multipliers");
        feature("archery", "sniping", "gravity multipliers for bow and crossbow arrows");
        feature("archery", "arrow_drops", "mobs drop the arrows they were shot with\n#lizardcore:drops_normal_arrow drop as plain arrows");

        feature("mobs", "skeleton_rework", "swap to a wooden sword when hit in melee or out of arrows, keep their distance otherwise");
        feature("mobs", "pillager_rework", "fetch backup, swap to swords up close or out of arrows, split into melee/ranged squads");
        feature("mobs", "spider_rework", "#lizardcore:spider_rework shoot slowing webs");
        feature("mobs", "creeper_rework", "no block damage, spread glow lichen instead");
        feature("mobs", "rabbit_pathfinding", "rabbits climb blocks and reach carrots\nno mob gets stuck on a path forever");
        feature("mobs", "adults_only", "for #lizardcore:no_babies");
        feature("mobs", "sunlit_leaves", "no monsters spawn in daytime under #lizardcore:sunlit_leaves");
        feature("mobs", "loot_tables", "removes drops listed in data/lizardcore/loot_modifiers\nno gear drops from #lizardcore:no_equipment_drops");

        feature("mining", "needs_tool", "#lizardcore:needs_tool blocks can't be broken w/o the right tool\nbroken tools count as hands");
        feature("mining", "layered_mining_level", "in the depths, tools also can't harvest #lizardcore:depths/<tier tag>\ne.g. depths/minecraft/incorrect_for_iron_tool");
        feature("mining", "drill_mining_level", "#lizardcore:iron_tier_drills and drills on contraptions mine like an iron pick\nneeds create");
        feature("mining", "explosion_mining_level", "only break what their tier can mine, set in the lizardcore:explosion_tier data map");

        feature("tools", "broken_items", "items stop at 0 durability instead of vanishing, can be repaired");
        feature("tools", "adzes", "hoes strip, scrape and unwax, axes don't anymore\nalso mine as an axe, shovel and pick of their tier at half speed");
        feature("tools", "prospecting_kit", "right click stone to list the biome's #lizardcore:prospectable and no man's land veins");
        feature("tools", "tuning_fork", "dings brighter the closer the nearest #lizardcore:tuning_forkable or vein is\noffhand item w/ a lizardcore:tuner entry narrows it down");
        feature("tools", "portal_compasses", "point to the nearest known nether portal in the nether, end gateway in the end");
        feature("tools", "spyglass", "scroll to zoom, back to 10x each time you raise it");

        feature("crafting", "tool_rework", "flint tools (wooden) from flint\ncopper tools (stone) from copper + tool handles\niron tools on the smithing table\ncopper armor (chainmail) and shears from copper\none hook per craft\nvanilla recipes for these are off");
        feature("crafting", "early_game", "mud cob, mud bricks, firestarter, campfire glass and bottles\npebble cobblestone, 2x2 kiln (furnace) and crafting table\nblast furnace from #lizardcore:blast_bricks\niron/lead smithing table, stone cauldron, copper tree tap\nstone ores mine at flint tier, deepslate ones at iron (always on), kilns refuse #lizardcore:kiln_refuses");
        feature("crafting", "toolbelt", "permanent 3x3 crafting in your inventory, kept on death");
        feature("crafting", "metal_recycling", "blast metal items back into metal, based on their cheapest recipe\nskips #lizardcore:not_recyclable");
        feature("crafting", "wood_recycling", "crush wooden items back into planks, based on their cheapest recipe\nskips #lizardcore:not_wood_recyclable\nneeds create");
        feature("crafting", "strict_fuels", "only what's in neoforge's furnace_fuels data map burns, at the time it says\nbeats fuels that mods hardcode");
        feature("crafting", "metal_cogwheels", "right click a cogwheel w/ an ingot\niron, copper, gold, lead, zinc, brass, netherite or andesite alloy\nneeds bits 'n' bobs");

        CATEGORY.put("fall_damage", "player");
        feature("player", "no_fluid_climbing", "only in fluids that flow down, riptide and climbable blocks still work");
        feature("player", "food_groups", "one food per #lizardcore:food_groups/* while digesting\nneeds melancholic hunger");
        feature("player", "food_blocks_offhand", "no offhand use or placing while holding food");

        feature("world", "fresh_copper_drops", "weathered copper drops unweathered, waxed stays waxed");
        feature("world", "placed_fluids_fall", "from buckets, until something holds them");
        feature("world", "wash_away", "flowing water breaks #lizardcore:washes_away");
        feature("world", "no_torch_placing", "#lizardcore:unplaceable_torches");
        feature("world", "torchflower_light", null);
        feature("world", "azalea_no_tree", null);
        feature("world", "sconce_swap", "torches and no man's land sconces in structures become supplementaries sconces");
        feature("world", "no_nether_portals", null);
        feature("world", "no_stronghold_portal_room", null);
        feature("world", "workstation_swap", null);

        feature("interface", "renames", null);
        feature("interface", "no_recipe_book", null);
        feature("interface", "smithing_table_cleanup", "no template slot art or onboarding tooltips");
        feature("interface", "smithing_tooltip_cleanup", "no \"applies to\" lines on templates");
        feature("interface", "sleep_tips", "in bed instead of chat");
        feature("interface", "no_debug_screen", "f3+t, f3+h and f3+f4 still work");
        feature("interface", "default_options", "copies config/lizardcore/defaultoptions.txt to options.txt on first launch");

        feature("performance", "fast_locate", "parallel /locate, structure locating and map biome previews");
        feature("performance", "climate_cache", null);
        feature("performance", "leak_fixes", "lambdynamiclights, no man's land, modernfix");
    }

    private static void feature(String category, String key, String description) {
        CATEGORY.put(key, category);
        DESCRIPTIONS.put(key, description);
    }

    static boolean defaultOn(String key) {
        return !OFF_BY_DEFAULT.contains(key);
    }

    static String path(String key) {
        return CATEGORY.get(key) + "." + key;
    }

    static String toggle(String key) {
        return HAS_SETTINGS.contains(key) ? path(key) + ".enabled" : path(key);
    }

    private static Map<String, Boolean> early;

    private Features() {}

    public static synchronized boolean on(String key) {
        if (early == null) early = readEarly();
        return early.getOrDefault(key, defaultOn(key));
    }

    private static Map<String, Boolean> readEarly() {
        Map<String, Boolean> out = new LinkedHashMap<>();
        Path dir = FMLPaths.CONFIGDIR.get();
        Path toml = dir.resolve(FILE);
        Path old = dir.resolve(OLD_FILE);
        if (!Files.exists(toml) && Files.isRegularFile(old)) {
            try {
                Files.move(old, toml);
            } catch (IOException e) {
                LogUtils.getLogger().error("Could not move {} to {}", old, toml, e);
            }
        }
        if (Files.isRegularFile(toml)) {
            try {
                CommentedConfig config = ordered();
                try (Reader r = Files.newBufferedReader(toml)) {
                    new TomlParser().parse(r, config, ParsingMode.REPLACE);
                }
                if (config.get(OLD_SECTION) instanceof Config) {
                    config = regroup(config);
                    new TomlWriter().write(config, toml, WritingMode.REPLACE);
                }
                for (String k : DESCRIPTIONS.keySet()) {
                    if (config.get(toggle(k)) instanceof Boolean v) out.put(k, v);
                }
            } catch (Exception e) {
                LogUtils.getLogger().error("Could not read {}", toml, e);
            }
            return out;
        }
        return out;
    }

    private static CommentedConfig ordered() {
        return TomlFormat.instance().createConfig(LinkedHashMap::new);
    }

    private static CommentedConfig regroup(Config old) {
        Config toggles = old.get(OLD_SECTION);
        CommentedConfig config = ordered();
        for (String k : CATEGORY.keySet()) {
            if (DESCRIPTIONS.containsKey(k)) config.set(toggle(k), toggles.get(k) instanceof Boolean v ? v : defaultOn(k));
            if (old.get(k) instanceof Config settings) {
                settings.valueMap().forEach((name, v) -> config.set(path(k) + "." + name, v));
            }
        }
        move(old, "prospecting.kit_cooldown", config, path("prospecting_kit") + ".cooldown");
        move(old, "prospecting.fork_cooldown", config, path("tuning_fork") + ".cooldown");
        move(old, "prospecting.fork_radius", config, path("tuning_fork") + ".radius");
        return config;
    }

    private static void move(Config from, String oldPath, Config to, String newPath) {
        Object value = from.get(oldPath);
        if (value != null) to.set(newPath, value);
    }
}
