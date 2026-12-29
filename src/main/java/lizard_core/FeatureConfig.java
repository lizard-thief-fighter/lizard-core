package lizard_core;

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
    public static final ModConfigSpec.DoubleValue SKELETON_SWORD_RANGE;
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
        b.comment("Feature toggles. Changes apply after a restart.").push(Features.SECTION);
        Features.DESCRIPTIONS.forEach((k, d) -> b.comment(d).define(k, true));
        b.pop();

        b.push("fall_damage");
        FALL_DAMAGE_HEIGHT = b.comment("Falls up to this many blocks don't hurt. Vanilla is 3. Mobs with their own safe height keep it.").defineInRange("min_height", 4.0, 0.0, 1024.0);
        b.pop();

        b.push("no_fluid_climbing");
        FLUID_SINK_SPEED = b.comment("Slowest speed players sink at in fluids that flow down, in blocks per second.").defineInRange("sink_speed", 2.0, 0.0, 20.0);
        b.pop();

        b.push("sniping");
        SNIPING_PLAYER = b.comment("Gravity multiplier for arrows shot by players.").defineInRange("player_gravity", 0.25, 0.0, 1.0);
        SNIPING_MOB = b.comment("Gravity multiplier for arrows shot by mobs. Mob aim assumes vanilla gravity, so values below 1 make them overshoot.").defineInRange("mob_gravity", 1.0, 0.0, 1.0);
        b.pop();

        b.push("arrow_drops");
        ARROW_DROP_CHANCE = b.comment("Chance for each arrow stuck in a mob to drop when it dies.").defineInRange("chance", 0.5, 0.0, 1.0);
        b.pop();

        b.push("creeper_rework");
        CREEPER_LICHEN_COVERAGE = b.comment("Chance per exposed sturdy face in the blast radius to get glow lichen.").defineInRange("lichen_coverage", 0.35, 0.0, 1.0);
        b.pop();

        b.push("bow_draw");
        BOW_MIN_DRAW_TICKS = b.comment("Ticks a bow must be drawn before it fires at all. Full draw is 20.").defineInRange("min_draw_ticks", 16, 1, 20);
        BOW_EARLY_SPREAD = b.comment("Spread for shots released before full draw. Vanilla player spread is 1.0.").defineInRange("early_spread", 1.0, 0.0, 20.0);
        BOW_GRACE_TICKS = b.comment("Ticks after full draw where shots have no spread and crit. Later shots don't crit.").defineInRange("grace_ticks", 10, 0, 200);
        BOW_SPREAD_PER_TICK = b.comment("Spread added per tick held past the grace period.").defineInRange("spread_per_tick", 0.1, 0.0, 10.0);
        BOW_MAX_SPREAD = b.comment("Maximum spread.").defineInRange("max_spread", 3.0, 0.0, 20.0);
        b.pop();

        b.push("arrow_damage");
        BOW_DAMAGE = b.comment("Damage of a non-crit bow arrow, no randomness.").defineInRange("bow", 5, 0, 1000);
        BOW_CRIT_DAMAGE = b.comment("Damage of a crit bow arrow, no randomness.").defineInRange("bow_crit", 8, 0, 1000);
        CROSSBOW_DAMAGE = b.comment("Damage of a crossbow arrow, no randomness.").defineInRange("crossbow", 10, 0, 1000);
        ARROW_DAMAGE_MOBS = b.comment("Also use these values for arrows shot by mobs.").define("apply_to_mobs", false);
        b.pop();

        b.push("projectile_speed");
        BOW_SPEED = b.comment("Multiplier on player bow shot speed (vanilla full draw is 3.0 blocks/tick).").defineInRange("bow", 1.0, 0.1, 10.0);
        CROSSBOW_SPEED = b.comment("Multiplier on player crossbow shot speed (vanilla arrows 3.15, fireworks 1.6).").defineInRange("crossbow", 1.0, 0.1, 10.0);
        ENEMY_PROJECTILE_SPEED = b.comment("Multiplier on the speed of projectiles shot by hostile mobs, so they can be reacted to and dodged. Their gravity is scaled to match, so mob aim still lands.").defineInRange("enemy", 0.75, 0.1, 10.0);
        b.pop();

        b.push("needs_tool");
        NEEDS_TOOL_FOR_DROPS = b.comment("Also treat every block that needs a correct tool to drop loot as needs_tool.").define("tool_required_for_drops", true);
        b.pop();

        b.push("explosion_mining_level");
        DEFAULT_EXPLOSION_TIER = b.comment("Incorrect-blocks tag for explosions without a lizard_core:explosion_tier entry (incl. beds and respawn anchors). Empty = vanilla.").define("default_tier", "minecraft:incorrect_for_netherite_tool");
        b.pop();

        b.push("layered_mining_level");
        DEPTHS_Y = b.comment("The depths tags apply below this height in the Overworld.").defineInRange("depths_y", 20, -2048, 2048);
        DEPTHS_NETHER_AND_END = b.comment("Also use the depths tags everywhere in the Nether and the End.").define("nether_and_end", false);
        b.pop();

        b.push("skeleton_rework");
        SKELETON_HEALTH = b.comment("Max health of skeletons, strays and bogged.").defineInRange("health", 12.0, 1.0, 1024.0);
        SKELETON_SWORD_RANGE = b.comment("Distance at which skeletons put the bow away (after the current shot) and draw a stone sword. A melee hit makes them do it at once from any distance.").defineInRange("sword_range", 4.0, 0.0, 64.0);
        SKELETON_BOW_RANGE = b.comment("Distance at which skeletons and pillagers go back to the bow or crossbow.").defineInRange("bow_range", 8.0, 0.0, 64.0);
        SKELETON_FLEE_RANGE = b.comment("Skeletons holding a bow back off when the target is closer than this.").defineInRange("flee_range", 5.0, 0.0, 64.0);
        SWAP_TICKS = b.comment("Ticks after drawing the melee weapon before it can hit (skeletons and pillagers). They move in right away.").defineInRange("swap_ticks", 10, 0, 200);
        b.pop();

        b.push("pillager_rework");
        PILLAGER_SWORD_RANGE = b.comment("Distance at which a pillager switches to an iron sword (Farmer's Delight iron knife if installed).").defineInRange("sword_range", 4.0, 0.0, 64.0);
        PILLAGER_FLEE = b.comment("A pillager alone on a player with no idle pillager nearby runs away (named ones stay).").define("flee_when_alone", true);
        PILLAGER_DESPAWN = b.comment("Fleeing pillagers despawn after 2 s out of the player's sight.").define("despawn_when_unseen", true);
        b.pop();

        b.push("spider_rework");
        SPIDER_INTERVAL = b.comment("Ticks between web shots.").defineInRange("interval", 160, 1, 6000);
        SPIDER_MIN_RANGE = b.comment("Spiders only shoot when the target is further than this.").defineInRange("min_range", 6.0, 0.0, 64.0);
        SPIDER_MAX_RANGE = b.comment("Spiders don't shoot past this.").defineInRange("max_range", 20.0, 0.0, 64.0);
        SPIDER_SLOW_TICKS = b.comment("Slowness duration on hit.").defineInRange("slowness_ticks", 100, 1, 6000);
        SPIDER_SLOW_LEVEL = b.comment("Slowness level on hit (1 = Slowness I).").defineInRange("slowness_level", 1, 1, 10);
        SPIDER_WEB_SPEED = b.comment("Web shot speed in blocks per tick (snowballs are 1.5).").defineInRange("web_speed", 1.6, 0.1, 5.0);
        b.pop();

        b.push("parrying");
        PARRY_PERFECT = b.comment("Parrying a hit within this many ticks of raising the weapon exposes the attacker to a crit, or puts the projectile in your inventory.").defineInRange("perfect_ticks", 10, 0, 200);
        PARRY_RECOVERY = b.comment("Ticks before the weapon can be raised again after landing a parry or letting go.").defineInRange("recovery_ticks", 10, 0, 600);
        PARRY_BLOCK_SPEED = b.comment("Walking speed multiplier while blocking.").defineInRange("block_speed", 0.8, 0.0, 1.0);
        PARRY_STUN = b.comment("Ticks a parried melee attacker is stunned: it can't move or attack, and players can't parry.").defineInRange("stun_ticks", 10, 0, 600);
        PARRY_EXPOSED_GRACE = b.comment("Extra ticks after the stun in which the next #lizard_core:can_parry_crit hit on the attacker still gets the parry crit.").defineInRange("exposed_grace_ticks", 10, 0, 600);
        PARRY_CRIT_BONUS = b.comment("Damage bonus for hitting a parried attacker with a #lizard_core:can_parry_crit weapon (0.5 = +50%).").defineInRange("parry_crit_bonus", 0.5, 0.0, 10.0);
        JUMP_CRIT_BONUS = b.comment("Damage bonus for a jump crit with #lizard_core:can_jump_crit weapons (vanilla is 0.5). Stacks with the parry crit.").defineInRange("jump_crit_bonus", 0.5, 0.0, 10.0);
        PARRY_DEFLECT_ANGLE = b.comment("Degrees off straight back that parried projectiles fly.").defineInRange("deflect_angle", 30.0, 0.0, 180.0);
        b.pop();

        b.push("prospecting");
        KIT_COOLDOWN = b.comment("Prospecting kit cooldown in ticks.").defineInRange("kit_cooldown", 40, 0, 6000);
        FORK_COOLDOWN = b.comment("Tuning fork cooldown in ticks.").defineInRange("fork_cooldown", 20, 0, 6000);
        FORK_RADIUS = b.comment("Tuning fork search radius in blocks. Ring bands: 32+ chunks, 16-32, 4-16, 0-4.").defineInRange("fork_radius", 1024, 16, 4096);
        b.pop();

        b.push("renames");
        RENAME_RULES = b.comment("Display-name renames as \"id_token|From|To\". Applies to block/item/entity lang keys containing _id_token (biome and structure names untouched).")
                .defineListAllowEmpty("rules", java.util.List.of("dark_oak|Dark Oak|Yew", "jungle|Jungle|Mahogany", "enderman|Enderman|Voider", "ender_pearl|Ender Pearl|Voider Pearl", "ender_chest|Ender Chest|Voider Chest", "ender_eye|Eye of Ender|Eye of the Void", "eye_of_ender|Eye of Ender|Eye of the Void", "wooden_pickaxe|Wooden|Flint", "wooden_axe|Wooden|Flint", "wooden_hoe|Wooden|Flint", "wooden_spear|Wooden|Flint", "stone_pickaxe|Stone|Copper", "stone_axe|Stone|Copper", "stone_hoe|Stone|Copper", "stone_shovel|Stone|Copper", "stone_sword|Stone|Copper", "stone_spear|Stone|Copper", "=block.minecraft.furnace|Furnace|Kiln", "=container.furnace|Furnace|Kiln", "=item.minecraft.brick|Brick|Clay Brick", "=block.minecraft.bricks|Bricks|Clay Bricks", "=block.minecraft.brick_slab|Brick|Clay Brick", "=block.minecraft.brick_stairs|Brick|Clay Brick", "=block.minecraft.brick_wall|Brick|Clay Brick", "stone!end_stone!c_stones|Stone|Shale", "deepslate|Deepslate|Slate", "=block.minecraft.tripwire_hook|Tripwire Hook|Hook", "=block.minecraft.redstone_torch|Redstone Torch|Redstone Node", "=block.minecraft.redstone_wall_torch|Redstone Wall Torch|Redstone Wall Node", "virid|Virid|Azalea", "=block.supplementaries.crank|Crank|Redstone Crank", "=block.create.hand_crank|Hand Crank|Mechanical Crank", "=item.minecraft.chainmail_helmet|Chainmail|Copper", "=item.minecraft.chainmail_chestplate|Chainmail|Copper", "=item.minecraft.chainmail_leggings|Chainmail|Copper", "=item.minecraft.chainmail_boots|Chainmail|Copper"), () -> "token|From|To", o -> o instanceof String);
        b.pop();

        b.push("workstation_swap");
        WORKSTATION_RULES = b.comment("Extra workstations as \"profession|block\", e.g. \"minecraft:fletcher|minecraft:crafting_table\". The original workstation keeps working. Blocks that are already a workstation or other point of interest are skipped with a warning in the log.")
                .defineListAllowEmpty("rules", java.util.List.<String>of(), () -> "minecraft:fletcher|minecraft:crafting_table", o -> o instanceof String);
        b.pop();

        SPEC = b.build();
    }

    private FeatureConfig() {}
}
