package lizardcore;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class FeatureConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue SNIPING_PLAYER;
    public static final ModConfigSpec.DoubleValue SNIPING_MOB;
    public static final ModConfigSpec.DoubleValue ARROW_DROP_CHANCE;
    public static final ModConfigSpec.DoubleValue CREEPER_LICHEN_COVERAGE;
    public static final ModConfigSpec.IntValue BOW_MIN_DRAW_TICKS;
    public static final ModConfigSpec.DoubleValue BOW_EARLY_SPREAD;
    public static final ModConfigSpec.IntValue BOW_GRACE_TICKS;
    public static final ModConfigSpec.DoubleValue BOW_SPREAD_PER_TICK;
    public static final ModConfigSpec.DoubleValue BOW_MAX_SPREAD;
    public static final ModConfigSpec.IntValue BOW_DAMAGE;
    public static final ModConfigSpec.IntValue BOW_CRIT_DAMAGE;
    public static final ModConfigSpec.IntValue CROSSBOW_DAMAGE;
    public static final ModConfigSpec.BooleanValue ARROW_DAMAGE_MOBS;
    public static final ModConfigSpec.DoubleValue BOW_SPEED;
    public static final ModConfigSpec.IntValue DEPTHS_Y;
    public static final ModConfigSpec.BooleanValue DEPTHS_NETHER_AND_END;
    public static final ModConfigSpec.DoubleValue SKELETON_HEALTH;
    public static final ModConfigSpec.IntValue SKELETON_ARROWS;
    public static final ModConfigSpec.IntValue PILLAGER_ARROWS;
    public static final ModConfigSpec.DoubleValue SKELETON_BOW_RANGE;
    public static final ModConfigSpec.DoubleValue SKELETON_FLEE_RANGE;
    public static final ModConfigSpec.IntValue SWAP_TICKS;
    public static final ModConfigSpec.DoubleValue PILLAGER_SWORD_RANGE;
    public static final ModConfigSpec.BooleanValue PILLAGER_FLEE;
    public static final ModConfigSpec.BooleanValue PILLAGER_DESPAWN;
    public static final ModConfigSpec.IntValue SPIDER_INTERVAL;
    public static final ModConfigSpec.DoubleValue SPIDER_MIN_RANGE;
    public static final ModConfigSpec.DoubleValue SPIDER_MAX_RANGE;
    public static final ModConfigSpec.IntValue SPIDER_SLOW_TICKS;
    public static final ModConfigSpec.IntValue SPIDER_SLOW_LEVEL;
    public static final ModConfigSpec.DoubleValue SPIDER_WEB_SPEED;
    public static final ModConfigSpec.IntValue PARRY_PERFECT;
    public static final ModConfigSpec.DoubleValue PARRY_BLOCK_SPEED;
    public static final ModConfigSpec.IntValue KIT_COOLDOWN;
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> RENAME_RULES;
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> WORKSTATION_RULES;
    public static final ModConfigSpec.IntValue FORK_COOLDOWN;
    public static final ModConfigSpec.IntValue FORK_RADIUS;
    public static final ModConfigSpec.DoubleValue SPYGLASS_MAX_ZOOM;
    public static final ModConfigSpec.DoubleValue SPYGLASS_SCROLL_STEP;
    public static final ModConfigSpec.BooleanValue SPYGLASS_SMOOTH_CAMERA;
    public static final ModConfigSpec.BooleanValue SPYGLASS_HIDE_CROSSHAIR;
    public static final ModConfigSpec.IntValue PARRY_RECOVERY;
    public static final ModConfigSpec.IntValue PARRY_STUN;
    public static final ModConfigSpec.IntValue PARRY_EXPOSED_GRACE;
    public static final ModConfigSpec.DoubleValue PARRY_CRIT_BONUS;
    public static final ModConfigSpec.DoubleValue JUMP_CRIT_BONUS;
    public static final ModConfigSpec.DoubleValue PARRY_DEFLECT_ANGLE;
    public static final ModConfigSpec.BooleanValue NEEDS_TOOL_FOR_DROPS;
    public static final ModConfigSpec.ConfigValue<String> DEFAULT_EXPLOSION_TIER;
    public static final ModConfigSpec.DoubleValue CROSSBOW_SPEED;
    public static final ModConfigSpec.DoubleValue ENEMY_PROJECTILE_SPEED;

    public static final ModConfigSpec.DoubleValue FALL_DAMAGE_HEIGHT;
    public static final ModConfigSpec.DoubleValue FLUID_SINK_SPEED;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        Features.DESCRIPTIONS.forEach((k, d) -> {
            if (d != null) b.comment(d);
            b.define(Features.toggle(k), true);
        });

        b.push(Features.path("fall_damage"));
        FALL_DAMAGE_HEIGHT = b.comment("vanilla is 3, mobs w/ their own safe height keep it").defineInRange("min_height", 4.0, 0.0, 1024.0);
        b.pop(2);

        b.push(Features.path("no_fluid_climbing"));
        FLUID_SINK_SPEED = b.comment("slowest you sink, blocks/sec").defineInRange("sink_speed", 2.0, 0.0, 20.0);
        b.pop(2);

        b.push(Features.path("sniping"));
        SNIPING_PLAYER = b.defineInRange("player_gravity", 0.25, 0.0, 1.0);
        SNIPING_MOB = b.comment("mobs aim for vanilla gravity, below 1 they overshoot").defineInRange("mob_gravity", 1.0, 0.0, 1.0);
        b.pop(2);

        b.push(Features.path("arrow_drops"));
        ARROW_DROP_CHANCE = b.comment("per arrow").defineInRange("chance", 0.5, 0.0, 1.0);
        b.pop(2);

        b.push(Features.path("creeper_rework"));
        CREEPER_LICHEN_COVERAGE = b.comment("chance per exposed face in the blast").defineInRange("lichen_coverage", 0.35, 0.0, 1.0);
        b.pop(2);

        b.push(Features.path("bow_draw"));
        BOW_MIN_DRAW_TICKS = b.comment("full draw is 20").defineInRange("min_draw_ticks", 16, 1, 20);
        BOW_EARLY_SPREAD = b.comment("before full draw, vanilla is 1.0").defineInRange("early_spread", 1.0, 0.0, 20.0);
        BOW_GRACE_TICKS = b.comment("perfect aim and crits for this long after full draw").defineInRange("grace_ticks", 10, 0, 200);
        BOW_SPREAD_PER_TICK = b.comment("after the grace period").defineInRange("spread_per_tick", 0.1, 0.0, 10.0);
        BOW_MAX_SPREAD = b.defineInRange("max_spread", 3.0, 0.0, 20.0);
        b.pop(2);

        b.push(Features.path("arrow_damage"));
        BOW_DAMAGE = b.defineInRange("bow", 5, 0, 1000);
        BOW_CRIT_DAMAGE = b.defineInRange("bow_crit", 8, 0, 1000);
        CROSSBOW_DAMAGE = b.defineInRange("crossbow", 10, 0, 1000);
        ARROW_DAMAGE_MOBS = b.define("apply_to_mobs", false);
        b.pop(2);

        b.push(Features.path("projectile_speed"));
        BOW_SPEED = b.comment("vanilla full draw is 3.0 blocks/tick").defineInRange("bow", 1.0, 0.1, 10.0);
        CROSSBOW_SPEED = b.comment("vanilla is 3.15 blocks/tick for arrows, 1.6 for fireworks").defineInRange("crossbow", 1.0, 0.1, 10.0);
        ENEMY_PROJECTILE_SPEED = b.comment("gravity scales to match, so they still aim right").defineInRange("enemy", 0.75, 0.1, 10.0);
        b.pop(2);

        b.push(Features.path("needs_tool"));
        NEEDS_TOOL_FOR_DROPS = b.comment("covers every block that needs a tool to drop").define("tool_required_for_drops", true);
        b.pop(2);

        b.push(Features.path("explosion_mining_level"));
        DEFAULT_EXPLOSION_TIER = b.comment("for anything not in the data map, beds and anchors included\nempty = vanilla").define("default_tier", "minecraft:incorrect_for_netherite_tool");
        b.pop(2);

        b.push(Features.path("layered_mining_level"));
        DEPTHS_Y = b.comment("the depths start below this in the overworld").defineInRange("depths_y", 20, -2048, 2048);
        DEPTHS_NETHER_AND_END = b.comment("count as the depths everywhere").define("nether_and_end", false);
        b.pop(2);

        b.push(Features.path("skeleton_rework"));
        SKELETON_HEALTH = b.comment("strays and bogged too").defineInRange("health", 12.0, 1.0, 1024.0);
        SKELETON_ARROWS = b.comment("then melee at any range until the target is gone").defineInRange("arrows", 5, 1, 1000);
        SKELETON_BOW_RANGE = b.comment("back to the bow past this, pillagers use it too").defineInRange("bow_range", 8.0, 0.0, 64.0);
        SKELETON_FLEE_RANGE = b.comment("only w/ a bow out").defineInRange("flee_range", 5.0, 0.0, 64.0);
        SWAP_TICKS = b.comment("wait before they can hit after swapping to melee, pillagers use it too").defineInRange("swap_ticks", 10, 0, 200);
        b.pop(2);

        b.push(Features.path("pillager_rework"));
        PILLAGER_SWORD_RANGE = b.comment("copper knife, or copper sword w/o farmer's delight").defineInRange("sword_range", 4.0, 0.0, 64.0);
        PILLAGER_ARROWS = b.comment("then melee at any range until the target is gone").defineInRange("arrows", 8, 1, 1000);
        PILLAGER_FLEE = b.comment("named ones stay").define("flee_when_alone", true);
        PILLAGER_DESPAWN = b.comment("only while fleeing, after 2 sec").define("despawn_when_unseen", true);
        b.pop(2);

        b.push(Features.path("spider_rework"));
        SPIDER_INTERVAL = b.comment("ticks between webs").defineInRange("interval", 160, 1, 6000);
        SPIDER_MIN_RANGE = b.defineInRange("min_range", 6.0, 0.0, 64.0);
        SPIDER_MAX_RANGE = b.defineInRange("max_range", 20.0, 0.0, 64.0);
        SPIDER_SLOW_TICKS = b.defineInRange("slowness_ticks", 100, 1, 6000);
        SPIDER_SLOW_LEVEL = b.defineInRange("slowness_level", 1, 1, 10);
        SPIDER_WEB_SPEED = b.comment("blocks/tick, snowballs are 1.5").defineInRange("web_speed", 1.6, 0.1, 5.0);
        b.pop(2);

        b.push(Features.path("parrying"));
        PARRY_PERFECT = b.comment("window for a well timed parry, from raising the weapon").defineInRange("perfect_ticks", 10, 0, 200);
        PARRY_RECOVERY = b.comment("wait before blocking again, after a parry or letting go").defineInRange("recovery_ticks", 10, 0, 600);
        PARRY_BLOCK_SPEED = b.comment("walk speed multiplier").defineInRange("block_speed", 0.8, 0.0, 1.0);
        PARRY_STUN = b.defineInRange("stun_ticks", 10, 0, 600);
        PARRY_EXPOSED_GRACE = b.comment("time after the stun to land the parry crit").defineInRange("exposed_grace_ticks", 10, 0, 600);
        PARRY_CRIT_BONUS = b.comment("0.5 = +50%, only #lizardcore:can_parry_crit weapons").defineInRange("parry_crit_bonus", 0.5, 0.0, 10.0);
        JUMP_CRIT_BONUS = b.comment("only #lizardcore:can_jump_crit weapons").defineInRange("jump_crit_bonus", 0.5, 0.0, 10.0);
        PARRY_DEFLECT_ANGLE = b.comment("degrees off straight back").defineInRange("deflect_angle", 30.0, 0.0, 180.0);
        b.pop(2);

        b.push(Features.path("prospecting_kit"));
        KIT_COOLDOWN = b.comment("ticks").defineInRange("cooldown", 40, 0, 6000);
        b.pop(2);

        b.push(Features.path("tuning_fork"));
        FORK_COOLDOWN = b.comment("ticks").defineInRange("cooldown", 20, 0, 6000);
        FORK_RADIUS = b.comment("blocks, the ding changes at 4, 16 and 32 chunks").defineInRange("radius", 1024, 16, 4096);
        b.pop(2);

        b.push(Features.path("spyglass"));
        SPYGLASS_MAX_ZOOM = b.comment("vanilla is 10").defineInRange("max_zoom", 100.0, 10.0, 1000.0);
        SPYGLASS_SCROLL_STEP = b.comment("0.2 = 20% per notch").defineInRange("scroll_step", 0.2, 0.01, 1.0);
        SPYGLASS_SMOOTH_CAMERA = b.define("smooth_camera", false);
        SPYGLASS_HIDE_CROSSHAIR = b.define("hide_crosshair", true);
        b.pop(2);

        b.push(Features.path("renames"));
        RENAME_RULES = b.comment("\"id_token|From|To\", for block/item/entity names w/ _id_token in the lang key")
                .defineListAllowEmpty("rules", java.util.List.of(
                        "dark_oak|Dark Oak|Yew",
                        "jungle|Jungle|Mahogany",
                        "wooden_pickaxe|Wooden|Flint",
                        "wooden_axe|Wooden|Flint",
                        "wooden_hoe|Wooden|Flint",
                        "wooden_spear|Wooden|Flint",
                        "stone_pickaxe|Stone|Copper",
                        "stone_axe|Stone|Copper",
                        "stone_hoe|Stone|Copper",
                        "stone_shovel|Stone|Copper",
                        "stone_sword|Stone|Copper",
                        "stone_spear|Stone|Copper",
                        "=block.minecraft.furnace|Furnace|Kiln",
                        "=container.furnace|Furnace|Kiln",
                        "=item.minecraft.brick|Brick|Clay Brick",
                        "=block.minecraft.bricks|Bricks|Clay Bricks",
                        "=block.minecraft.brick_slab|Brick|Clay Brick",
                        "=block.minecraft.brick_stairs|Brick|Clay Brick",
                        "=block.minecraft.brick_wall|Brick|Clay Brick",
                        "=block.minecraft.tripwire_hook|Tripwire Hook|Hook",
                        "=block.minecraft.redstone_torch|Redstone Torch|Redstone Node",
                        "=block.minecraft.redstone_wall_torch|Redstone Wall Torch|Redstone Node",
                        "redstone_ore|Redstone Ore|Cinnabar Ore",
                        "ores_redstone|Redstone Ore|Cinnabar Ore",
                        "=item.minecraft.chainmail_helmet|Chainmail|Copper",
                        "=item.minecraft.chainmail_chestplate|Chainmail|Copper",
                        "=item.minecraft.chainmail_leggings|Chainmail|Copper",
                        "=item.minecraft.chainmail_boots|Chainmail|Copper",
                        "=block.supplementaries.crank|Crank|Redstone Crank",
                        "=block.create.hand_crank|Hand Crank|Mechanical Crank",
                        "furnace_minecart|Minecart with Furnace|Powered Minecart",
                        "furnace_minecart|Furnace Minecart|Powered Minecart"), () -> "token|From|To", o -> o instanceof String);
        b.pop(2);

        b.push(Features.path("workstation_swap"));
        WORKSTATION_RULES = b.comment("\"profession|block\", e.g. \"minecraft:fletcher|minecraft:crafting_table\"\nthe original still works, blocks that are already a workstation or other poi are skipped")
                .defineListAllowEmpty("rules", java.util.List.<String>of(), () -> "minecraft:fletcher|minecraft:crafting_table", o -> o instanceof String);
        b.pop(2);

        SPEC = b.build();
    }

    private FeatureConfig() {}
}
