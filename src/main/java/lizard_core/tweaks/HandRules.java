package lizard_core.tweaks;

import lizard_core.Features;
import lizard_core.LizardCore;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class HandRules {
    public static final TagKey<Item> UNPLACEABLE_TORCHES = TagKey.create(Registries.ITEM, LizardCore.id("unplaceable_torches"));

    private HandRules() {}

    public static void register() {
        if (!Features.on("food_blocks_offhand")) return;
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, HandRules::onItem);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, HandRules::onBlock);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, HandRules::onEntity);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, HandRules::onEntitySpecific);
    }

    private static boolean blocked(PlayerInteractEvent e) {
        return e.getHand() == InteractionHand.OFF_HAND && e.getEntity().getMainHandItem().has(DataComponents.FOOD);
    }

    private static void onItem(PlayerInteractEvent.RightClickItem e) {
        if (!blocked(e)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
    }

    private static void onBlock(PlayerInteractEvent.RightClickBlock e) {
        if (!blocked(e)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
    }

    private static void onEntity(PlayerInteractEvent.EntityInteract e) {
        if (!blocked(e)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
    }

    private static void onEntitySpecific(PlayerInteractEvent.EntityInteractSpecific e) {
        if (!blocked(e)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
    }
}
