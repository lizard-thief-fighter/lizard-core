package lizardcore.tweaks;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.component.Tool;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import lizardcore.Features;
import lizardcore.LizardCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.registries.DeferredItem;

public final class EarlyGame {
    public static final DeferredItem<Item> MUD_COB = LizardCore.ITEMS.registerSimpleItem("mud_cob");
    public static final DeferredItem<Item> MUD_BRICK = LizardCore.ITEMS.registerSimpleItem("mud_brick");
    public static final DeferredItem<Item> FIRESTARTER = LizardCore.ITEMS.registerItem("firestarter", Firestarter::new, new Item.Properties().stacksTo(16));
    public static final TagKey<Item> KILN_REFUSES = TagKey.create(Registries.ITEM, LizardCore.id("kiln_refuses"));
    public static final TagKey<Block> FLINT_TIER_ORES = TagKey.create(Registries.BLOCK, LizardCore.id("flint_tier_ores"));
    public static final TagKey<Block> COPPER_TIER_ORES = TagKey.create(Registries.BLOCK, LizardCore.id("copper_tier_ores"));

    private EarlyGame() {}

    public static void register(IEventBus modBus) {
        if (!Features.on("early_game")) return;
        modBus.addListener(EventPriority.LOWEST, EarlyGame::oreTiers);
    }

    private static void oreTiers(ModifyDefaultComponentsEvent e) {
        Tool.Rule flint = drops(FLINT_TIER_ORES);
        Tool.Rule copper = drops(COPPER_TIER_ORES);
        e.getAllItems().filter(item -> minesStone(item.components().get(DataComponents.TOOL))).toList().forEach(item -> {
            Tool tool = item.components().get(DataComponents.TOOL);
            List<Tool.Rule> rules = new ArrayList<>(tool.rules());
            rules.addFirst(flint);
            if (!isWoodenTier(tool)) rules.addFirst(copper);
            e.modify(item, b -> b.set(DataComponents.TOOL, new Tool(List.copyOf(rules), tool.defaultMiningSpeed(), tool.damagePerBlock())));
        });
    }

    private static Tool.Rule drops(TagKey<Block> blocks) {
        return new Tool.Rule(BuiltInRegistries.BLOCK.getOrCreateTag(blocks), Optional.empty(), Optional.of(true));
    }

    private static boolean isWoodenTier(Tool tool) {
        return tool.rules().stream().anyMatch(rule -> rule.blocks().unwrapKey().filter(BlockTags.INCORRECT_FOR_WOODEN_TOOL::equals).isPresent());
    }

    private static boolean minesStone(Tool tool) {
        return tool != null && tool.rules().stream().anyMatch(rule -> rule.correctForDrops().orElse(false)
                && rule.blocks().unwrapKey().filter(BlockTags.MINEABLE_WITH_PICKAXE::equals).isPresent());
    }

    public static boolean kilnRefuses(ItemStack stack) {
        return Features.on("early_game") && stack.is(KILN_REFUSES);
    }

    public static final class Firestarter extends Item {
        public static final int DURATION = 32;

        public Firestarter(Properties properties) {
            super(properties);
        }

        private static boolean lightable(UseOnContext context) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            BlockState state = level.getBlockState(pos);
            return state.getBlock() instanceof TntBlock
                    || state.getToolModifiedState(context, ItemAbilities.FIRESTARTER_LIGHT, true) != null
                    || BaseFireBlock.canBePlacedAt(level, pos.relative(context.getClickedFace()), context.getHorizontalDirection());
        }

        private static boolean light(UseOnContext context, BlockHitResult hit) {
            Level level = context.getLevel();
            Player player = context.getPlayer();
            BlockState state = level.getBlockState(hit.getBlockPos());
            if (state.getBlock() instanceof TntBlock)
                return state.useItemOn(new ItemStack(Items.FLINT_AND_STEEL), level, player, context.getHand(), hit).consumesAction();
            return Items.FLINT_AND_STEEL.useOn(context).consumesAction();
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            Player player = context.getPlayer();
            if (player == null || !lightable(context)) return InteractionResult.PASS;
            player.startUsingItem(context.getHand());
            return InteractionResult.CONSUME;
        }

        @Override
        public int getUseDuration(ItemStack stack, LivingEntity entity) {
            return DURATION;
        }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) {
            return UseAnim.CUSTOM;
        }

        @Override
        public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
            if (level.isClientSide || remaining > DURATION - 7 || remaining % 4 != 0) return;
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 1.0F, 1.0F);
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            if (!(entity instanceof Player player)) return stack;
            BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
            if (hit.getType() != HitResult.Type.BLOCK) return stack;
            if (!level.mayInteract(player, hit.getBlockPos())) return stack;
            if (!light(new UseOnContext(level, player, player.getUsedItemHand(), stack, hit), hit)) return stack;
            stack.consume(1, player);
            return stack;
        }
    }
}
