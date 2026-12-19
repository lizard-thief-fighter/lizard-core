package lizard_core.tweaks;

import lizard_core.Features;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AzaleaBlock;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class TweakEvents {
    private TweakEvents() {}

    public static void register() {
        if (Features.on("broken_items")) {
            NeoForge.EVENT_BUS.addListener(TweakEvents::onEnchantments);
            NeoForge.EVENT_BUS.addListener(TweakEvents::onAttributes);
            NeoForge.EVENT_BUS.addListener(TweakEvents::onBreakSpeed);
            NeoForge.EVENT_BUS.addListener(TweakEvents::onHarvest);
            NeoForge.EVENT_BUS.addListener(TweakEvents::onUseItem);
            NeoForge.EVENT_BUS.addListener(TweakEvents::onUseOnBlock);
            NeoForge.EVENT_BUS.addListener(TweakEvents::onBrokenTooltip);
        }
        if (Features.on("azalea_no_tree")) NeoForge.EVENT_BUS.addListener(TweakEvents::onBonemeal);
        if (Features.on("smithing_tooltip_cleanup")) NeoForge.EVENT_BUS.addListener(TweakEvents::onSmithingTooltip);
    }

    private static void onEnchantments(GetEnchantmentLevelEvent e) {
        if (BrokenItems.isBroken(e.getStack())) e.getEnchantments().keySet().clear();
    }

    private static void onAttributes(ItemAttributeModifierEvent e) {
        if (BrokenItems.isBroken(e.getItemStack())) e.clearModifiers();
    }

    private static void onBreakSpeed(PlayerEvent.BreakSpeed e) {
        ItemStack held = e.getEntity().getMainHandItem();
        if (!BrokenItems.isBroken(held)) return;
        float tool = held.getDestroySpeed(e.getState());
        if (tool > 1.0F) e.setNewSpeed(e.getNewSpeed() / tool);
    }

    private static void onHarvest(PlayerEvent.HarvestCheck e) {
        if (BrokenItems.isBroken(e.getEntity().getMainHandItem()) && e.getTargetBlock().requiresCorrectToolForDrops()) e.setCanHarvest(false);
    }

    private static void onUseItem(PlayerInteractEvent.RightClickItem e) {
        if (!BrokenItems.isBroken(e.getItemStack())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
    }

    private static void onUseOnBlock(PlayerInteractEvent.RightClickBlock e) {
        if (BrokenItems.isBroken(e.getItemStack())) e.setUseItem(TriState.FALSE);
    }

    private static void onBrokenTooltip(ItemTooltipEvent e) {
        if (BrokenItems.isBroken(e.getItemStack()))
            e.getToolTip().add(Component.translatable("item.lizard_core.broken").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
    }

    private static void onBonemeal(BonemealEvent e) {
        if (e.getState().getBlock() instanceof AzaleaBlock) e.setCanceled(true);
    }

    private static void onSmithingTooltip(ItemTooltipEvent e) {
        var tip = e.getToolTip();
        for (int i = 0; i < tip.size(); i++) {
            if (tip.get(i).getContents() instanceof TranslatableContents t && t.getKey().equals("item.minecraft.smithing_template.applies_to")) {
                tip.remove(i);
                if (i < tip.size()) tip.remove(i);
                return;
            }
        }
    }
}
