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
        DESCRIPTIONS.put("no_recipe_book", "Turns off recipe unlocks and recipe book tracking, and hides the recipe book button.");
        DESCRIPTIONS.put("fast_locate", "Parallel /locate, structure locating and map biome previews.");
        DESCRIPTIONS.put("climate_cache", "Caches climate samples for repeated lookups.");
        DESCRIPTIONS.put("no_stronghold_portal_room", "Strongholds generate without the End portal room.");
        DESCRIPTIONS.put("food_groups", "One food per group (#lizard_core:food_groups/*) while digesting. Needs Melancholic Hunger.");
        DESCRIPTIONS.put("smithing_tooltip_cleanup", "Hides the \"Applies to\" lines on smithing templates.");
        DESCRIPTIONS.put("sleep_tips", "Shows tips in bed instead of chat.");
        DESCRIPTIONS.put("default_options", "Copies config/lizard_core/defaultoptions.txt to options.txt on first launch.");
        DESCRIPTIONS.put("leak_fixes", "Fixes memory leaks in LambDynamicLights, No Man's Land and ModernFix.");
        DESCRIPTIONS.put("loot_tables", "Removes drops listed in data/lizard_core/loot_modifiers (wool, golem iron, skeleton arrows, zombie drops, spider eyes) and equipment drops of #lizard_core:no_equipment_drops.");
        DESCRIPTIONS.put("fresh_copper_drops", "Exposed, weathered and oxidized copper blocks (anything in neoforge:oxidizables) drop as their unoxidized version; waxed ones stay waxed.");
        DESCRIPTIONS.put("no_nether_portals", "Nether portals can't be lit.");
        DESCRIPTIONS.put("sniping", "Lower gravity for arrows shot from bows and crossbows (see [sniping]).");
        DESCRIPTIONS.put("arrow_drops", "Arrows that hit a mob can drop when it dies (see [arrow_drops]); #lizard_core:drops_normal_arrow drop as plain arrows.");
        DESCRIPTIONS.put("adults_only", "Mobs in #lizard_core:no_babies spawn as adults.");
        DESCRIPTIONS.put("creeper_rework", "Creeper explosions don't break blocks and spread glow lichen instead (see [creeper_rework]).");
        DESCRIPTIONS.put("needs_tool", "Blocks in #lizard_core:needs_tool can't be broken without a correct tool (broken tools count as hands).");
        DESCRIPTIONS.put("layered_mining_level", "Below y 20 in the Overworld (see [layered_mining_level]), tiered tools also can't harvest #lizard_core:depths/<tier tag> (e.g. depths/minecraft/incorrect_for_iron_tool).");
        DESCRIPTIONS.put("drill_mining_level", "Create drills (#lizard_core:iron_tier_drills and drills on contraptions) only break what an iron pickaxe can. Needs Create.");
        DESCRIPTIONS.put("explosion_mining_level", "Explosions from entities in the lizard_core:explosion_tier data map only break blocks their tier can mine.");
        DESCRIPTIONS.put("spider_rework", "Spiders in #lizard_core:spider_rework shoot slowing webs at range (see [spider_rework]).");
        DESCRIPTIONS.put("skeleton_rework", "Skeletons get 12 hp, swap to a stone sword up close or when hit and keep their distance otherwise (see [skeleton_rework]).");
        DESCRIPTIONS.put("pillager_rework", "Pillagers fetch backup, swap to swords up close and split into melee/ranged squads (see [pillager_rework]).");
        DESCRIPTIONS.put("parrying", "Hold right-click with a #lizard_core:parry_melee / parry_missile weapon to block; hits are parried, stunning the attacker or deflecting the projectile, with a bonus for good timing (see [parrying]).");
        DESCRIPTIONS.put("full_hitboxes", "Living entity hit boxes for aiming, projectiles and melee reach are rounded up to whole blocks (min 1x1x1); overrides in the lizard_core:hitbox data map.");
        DESCRIPTIONS.put("prospecting_kit", "Right-click stone with the prospecting kit to list the #lizard_core:prospectable features and No Man's Land veins of that biome.");
        DESCRIPTIONS.put("tuning_fork", "Indexes #lizard_core:tuning_forkable features and veins as chunks generate; the tuning fork dings brighter the closer the nearest one is (offhand item with a lizard_core:tuner entry narrows it).");
        DESCRIPTIONS.put("renames", "Display-name renames for wood types, items and mobs (see [renames]); dark oak is yew, jungle wood is mahogany.");
        DESCRIPTIONS.put("tool_rework", "Flint tools (wooden pickaxe/axe/hoe/spear) from flint, copper tools (stone tier) from copper + tool handles, iron tools on the smithing table, copper armor (chainmail) from copper, copper shears, one hook per craft, vanilla recipes for those are off.");
        DESCRIPTIONS.put("sconce_swap", "Torches in generated structures, and No Man's Land's own sconces, are Supplementaries sconces. Needs Supplementaries.");
        DESCRIPTIONS.put("adzes", "Hoes are adzes: they strip, scrape and unwax, which axes no longer do. They also mine as an axe, shovel and pickaxe of their tier at half speed.");
        DESCRIPTIONS.put("portal_compasses", "Compasses point to the nearest known nether portal in the Nether and the nearest known end gateway in the End. Lodestone compasses are unchanged.");
        DESCRIPTIONS.put("early_game", "Early-game chain: mud cob and mud bricks, firestarter, campfire glass and bottles, pebble cobblestone, 2x2 kiln (furnace) and crafting table, blast furnace from #lizard_core:blast_bricks, iron/lead smithing table, stone cauldron, copper tree tap; stone ores mine at flint tier and kilns refuse #lizard_core:kiln_refuses.");
        DESCRIPTIONS.put("workstation_swap", "Extra workstation blocks for villager professions (see [workstation_swap]).");
        DESCRIPTIONS.put("toolbelt", "The toolbelt item permanently gives a player a 3x3 crafting grid in their inventory (kept on death).");
        DESCRIPTIONS.put("metal_cogwheels", "Right-click a cogwheel with an iron, copper, gold, lead, zinc, brass or netherite ingot or andesite alloy to give it that metal. Needs Bits 'n' Bobs.");
        DESCRIPTIONS.put("smithing_table_cleanup", "Smithing table: no template slot art or onboarding tooltips, titled \"Smithing\".");
        DESCRIPTIONS.put("projectile_speed", "Multipliers on player bow and crossbow shot speed (see [projectile_speed]).");
        DESCRIPTIONS.put("arrow_damage", "Fixed bow, bow crit and crossbow arrow damage with no randomness (see [arrow_damage]).");
        DESCRIPTIONS.put("metal_recycling", "Metal items blast back into the metal they were made of, worked out from their cheapest recipe on every reload. #lizard_core:not_recyclable is left out.");
        DESCRIPTIONS.put("no_torch_placing", "Items in #lizard_core:unplaceable_torches can't be placed.");
        DESCRIPTIONS.put("food_blocks_offhand", "The offhand item can't be used or placed while the main hand holds food.");
        DESCRIPTIONS.put("no_debug_screen", "Turns off the F3 screen and its shortcuts, except F3+T and F3+H.");
        DESCRIPTIONS.put("no_fluid_climbing", "Players can't move up in fluids that flow down, except with a riptide launch or something climbable (see [no_fluid_climbing]).");
        DESCRIPTIONS.put("placed_fluids_fall", "Fluid sources placed from a player's bucket fall until something holds them.");
        DESCRIPTIONS.put("bow_draw", "Bows need a minimum draw, are perfectly accurate and crit only in a short window after full draw (see [bow_draw]).");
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
