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
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.DeferredItem;

public final class EarlyGame {
    public static final DeferredItem<Item> MUD_COB = LizardCore.ITEMS.registerSimpleItem("mud_cob");
    public static final DeferredItem<Item> MUD_BRICK = LizardCore.ITEMS.registerSimpleItem("mud_brick");
    public static final DeferredItem<Item> FIRESTARTER = LizardCore.ITEMS.registerItem("firestarter", Firestarter::new, new Item.Properties().stacksTo(16));
    public static final TagKey<Item> KILN_REFUSES = TagKey.create(Registries.ITEM, LizardCore.id("kiln_refuses"));
    public static final TagKey<Block> FLINT_TIER_ORES = TagKey.create(Registries.BLOCK, LizardCore.id("flint_tier_ores"));

    private EarlyGame() {}

    public static void register(IEventBus modBus) {
        if (!Features.on("early_game")) return;
        modBus.addListener(EventPriority.LOWEST, EarlyGame::flintTierOres);
        NeoForge.EVENT_BUS.addListener(EarlyGame::onTooltip);
    }

    private static void flintTierOres(ModifyDefaultComponentsEvent e) {
        Tool.Rule ores = new Tool.Rule(BuiltInRegistries.BLOCK.getOrCreateTag(FLINT_TIER_ORES), Optional.empty(), Optional.of(true));
        e.getAllItems().filter(item -> minesStone(item.components().get(DataComponents.TOOL))).toList().forEach(item -> {
            Tool tool = item.components().get(DataComponents.TOOL);
            List<Tool.Rule> rules = new ArrayList<>(tool.rules());
            rules.addFirst(ores);
            e.modify(item, b -> b.set(DataComponents.TOOL, new Tool(List.copyOf(rules), tool.defaultMiningSpeed(), tool.damagePerBlock())));
        });
    }

    private static boolean minesStone(Tool tool) {
        return tool != null && tool.rules().stream().anyMatch(rule -> rule.correctForDrops().orElse(false)
                && rule.blocks().unwrapKey().filter(BlockTags.MINEABLE_WITH_PICKAXE::equals).isPresent());
    }

    public static boolean kilnRefuses(ItemStack stack) {
        return Features.on("early_game") && stack.is(KILN_REFUSES);
    }

    private static void onTooltip(ItemTooltipEvent e) {
        if (e.getItemStack().is(FIRESTARTER.get()))
            e.getToolTip().add(Component.translatable("item.lizardcore.firestarter.tooltip").withStyle(ChatFormatting.GRAY));
    }

    public static final class Firestarter extends Item {
        public static final int DURATION = 32;

        public Firestarter(Properties properties) {
            super(properties);
        }

        private static boolean lightable(BlockState state) {
            return CampfireBlock.canLight(state) || CandleBlock.canLight(state) || CandleCakeBlock.canLight(state);
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            Player player = context.getPlayer();
            if (player == null || !lightable(context.getLevel().getBlockState(context.getClickedPos()))) return InteractionResult.PASS;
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
            BlockPos pos = hit.getBlockPos();
            BlockState state = level.getBlockState(pos);
            if (!lightable(state)) return stack;
            level.playSound(player, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), 11);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            stack.consume(1, player);
            return stack;
        }
    }
}
