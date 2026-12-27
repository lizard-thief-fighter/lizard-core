package lizard_core.tweaks;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lizard_core.Features;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

public final class Adzes {
    private Adzes() {}

    public static final Set<ItemAbility> MOVED = Set.of(ItemAbilities.AXE_STRIP, ItemAbilities.AXE_SCRAPE, ItemAbilities.AXE_WAX_OFF);
    private static final Set<ItemAbility> DIGS = Set.of(ItemAbilities.AXE_DIG, ItemAbilities.SHOVEL_DIG, ItemAbilities.PICKAXE_DIG);
    private static final float SPEED = 0.5F;

    public static void register(IEventBus modBus) {
        if (!Features.on("adzes")) return;
        modBus.addListener(Adzes::onDefaultComponents);
        NeoForge.EVENT_BUS.addListener(Adzes::onToolUse);
        NeoForge.EVENT_BUS.addListener(Adzes::onBreakSpeed);
    }

    public static boolean gained(ItemAbility ability) {
        return MOVED.contains(ability) || DIGS.contains(ability);
    }

    private static void onDefaultComponents(ModifyDefaultComponentsEvent e) {
        e.getAllItems().filter(HoeItem.class::isInstance).toList().forEach(item -> addRules(e, item));
    }

    private static void addRules(ModifyDefaultComponentsEvent e, Item item) {
        Tool tool = item.components().get(DataComponents.TOOL);
        if (tool == null) return;
        float speed = ((HoeItem) item).getTier().getSpeed();
        List<Tool.Rule> rules = new ArrayList<>(tool.rules());
        rules.add(Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_AXE, speed));
        rules.add(Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_SHOVEL, speed));
        rules.add(Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_PICKAXE, speed));
        e.modify(item, b -> b.set(DataComponents.TOOL, new Tool(List.copyOf(rules), tool.defaultMiningSpeed(), tool.damagePerBlock())));
    }

    private static void onToolUse(BlockEvent.BlockToolModificationEvent e) {
        if (e.getHeldItemStack().getItem() instanceof AxeItem && MOVED.contains(e.getItemAbility())) e.setCanceled(true);
    }

    private static void onBreakSpeed(PlayerEvent.BreakSpeed e) {
        ItemStack held = e.getEntity().getMainHandItem();
        if (!(held.getItem() instanceof HoeItem) || BrokenItems.isBroken(held)) return;
        BlockState state = e.getState();
        if (state.is(BlockTags.MINEABLE_WITH_HOE)) return;
        if (state.is(BlockTags.MINEABLE_WITH_AXE) || state.is(BlockTags.MINEABLE_WITH_SHOVEL) || state.is(BlockTags.MINEABLE_WITH_PICKAXE))
            e.setNewSpeed(e.getNewSpeed() * SPEED);
    }

    public static InteractionResult scrape(UseOnContext context) {
        InteractionResult result = modify(context, ItemAbilities.AXE_STRIP, SoundEvents.AXE_STRIP, 0);
        if (!result.consumesAction()) result = modify(context, ItemAbilities.AXE_SCRAPE, SoundEvents.AXE_SCRAPE, 3005);
        if (!result.consumesAction()) result = modify(context, ItemAbilities.AXE_WAX_OFF, SoundEvents.AXE_WAX_OFF, 3004);
        return result;
    }

    private static InteractionResult modify(UseOnContext context, ItemAbility ability, SoundEvent sound, int particles) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState changed = level.getBlockState(pos).getToolModifiedState(context, ability, false);
        if (changed == null) return InteractionResult.PASS;
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (particles != 0) level.levelEvent(player, particles, pos, 0);
        if (player instanceof ServerPlayer server) CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(server, pos, stack);
        level.setBlock(pos, changed, 11);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, changed));
        if (player != null) stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
