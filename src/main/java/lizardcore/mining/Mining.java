package lizardcore.mining;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lizardcore.FeatureConfig;
import lizardcore.Features;
import lizardcore.LizardCore;
import lizardcore.tweaks.BrokenItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public final class Mining {
    private Mining() {}

    public static final TagKey<Block> NEEDS_TOOL = TagKey.create(Registries.BLOCK, LizardCore.id("needs_tool"));

    public static final TagKey<Block> IRON_TIER_DRILLS = TagKey.create(Registries.BLOCK, LizardCore.id("iron_tier_drills"));

    public record ExplosionTier(TagKey<Block> incorrect) {
        public static final Codec<ExplosionTier> CODEC = RecordCodecBuilder.create(i -> i.group(
                TagKey.codec(Registries.BLOCK).fieldOf("incorrect_for").forGetter(ExplosionTier::incorrect)).apply(i, ExplosionTier::new));
    }

    public static final DataMapType<EntityType<?>, ExplosionTier> EXPLOSION_TIER = DataMapType.builder(
            LizardCore.id("explosion_tier"), Registries.ENTITY_TYPE, ExplosionTier.CODEC).build();

    public static void register(IEventBus modBus) {
        modBus.addListener((RegisterDataMapTypesEvent e) -> e.register(EXPLOSION_TIER));
        if (Features.on("explosion_mining_level")) NeoForge.EVENT_BUS.addListener(Mining::onExplosion);
        if (Features.on("needs_tool") || Features.on("layered_mining_level")) {
            NeoForge.EVENT_BUS.addListener(Mining::onHarvestCheck);
            NeoForge.EVENT_BUS.addListener(Mining::onBreakSpeed);
        }
    }

    private static boolean lacksTool(Player player, BlockState state) {
        ItemStack held = player.getMainHandItem();
        return BrokenItems.isBroken(held) || !held.isCorrectToolForDrops(state);
    }

    private static boolean inDepths(Level level, BlockPos pos) {
        if (level.dimension() == Level.OVERWORLD) return pos.getY() < FeatureConfig.DEPTHS_Y.get();
        return FeatureConfig.DEPTHS_NETHER_AND_END.get() && (level.dimension() == Level.NETHER || level.dimension() == Level.END);
    }

    private static boolean deniedInDepths(Player player, Level level, BlockPos pos, BlockState state) {
        if (!Features.on("layered_mining_level") || !inDepths(level, pos)) return false;
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof TieredItem tiered) || BrokenItems.isBroken(held)) return false;
        return state.is(depthsTag(tiered.getTier().getIncorrectBlocksForDrops()));
    }

    private static TagKey<Block> depthsTag(TagKey<Block> incorrect) {
        ResourceLocation tier = incorrect.location();
        return TagKey.create(Registries.BLOCK, LizardCore.id("depths/" + tier.getNamespace() + "/" + tier.getPath()));
    }

    public static boolean deniedForIron(Level level, BlockPos pos, BlockState state) {
        return deniedFor(BlockTags.INCORRECT_FOR_IRON_TOOL, level, pos, state);
    }

    private static boolean deniedFor(TagKey<Block> incorrect, Level level, BlockPos pos, BlockState state) {
        return state.is(incorrect) || Features.on("layered_mining_level") && inDepths(level, pos) && state.is(depthsTag(incorrect));
    }

    private static boolean listed(BlockState state) {
        return Features.on("needs_tool") && (state.is(NEEDS_TOOL) || (FeatureConfig.NEEDS_TOOL_FOR_DROPS.get() && state.requiresCorrectToolForDrops()));
    }

    private static boolean cutsBamboo(Player player, BlockState state) {
        ItemStack held = player.getMainHandItem();
        return state.is(Blocks.BAMBOO) && !BrokenItems.isBroken(held) && held.canPerformAction(ItemAbilities.SWORD_DIG);
    }

    private static boolean needsTool(Player player, BlockState state) {
        return listed(state) && !cutsBamboo(player, state) && lacksTool(player, state);
    }

    private static void onHarvestCheck(PlayerEvent.HarvestCheck e) {
        if (!(e.getLevel() instanceof Level level)) return;
        if (needsTool(e.getEntity(), e.getTargetBlock()) || deniedInDepths(e.getEntity(), level, e.getPos(), e.getTargetBlock())) e.setCanHarvest(false);
    }

    private static void onBreakSpeed(PlayerEvent.BreakSpeed e) {
        if (!listed(e.getState())) return;
        Player player = e.getEntity();
        boolean depths = e.getPosition().map(pos -> deniedInDepths(player, player.level(), pos, e.getState())).orElse(false);
        if (depths || needsTool(player, e.getState())) e.setCanceled(true);
    }

    private static void onExplosion(ExplosionEvent.Detonate e) {
        Entity source = e.getExplosion().getDirectSourceEntity();
        ExplosionTier tier = source == null ? null : source.getType().builtInRegistryHolder().getData(EXPLOSION_TIER);
        TagKey<Block> incorrect;
        if (tier != null) {
            incorrect = tier.incorrect();
        } else {
            ResourceLocation id = ResourceLocation.tryParse(FeatureConfig.DEFAULT_EXPLOSION_TIER.get());
            if (id == null || FeatureConfig.DEFAULT_EXPLOSION_TIER.get().isBlank()) return;
            incorrect = TagKey.create(Registries.BLOCK, id);
        }
        e.getAffectedBlocks().removeIf(pos -> deniedFor(incorrect, e.getLevel(), pos, e.getLevel().getBlockState(pos)));
    }
}
