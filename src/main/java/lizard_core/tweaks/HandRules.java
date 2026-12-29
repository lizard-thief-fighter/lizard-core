package lizard_core.tweaks;

import java.util.function.Predicate;
import lizard_core.Features;
import lizard_core.LizardCore;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class HandRules {
    public static final TagKey<Item> UNPLACEABLE_TORCHES = TagKey.create(Registries.ITEM, LizardCore.id("unplaceable_torches"));

    private HandRules() {}

    public static void register() {
        if (!Features.on("food_blocks_offhand")) return;
        blockOffhandWhen(player -> player.getMainHandItem().has(DataComponents.FOOD));
    }

    public static void blockOffhandWhen(Predicate<Player> rule) {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (PlayerInteractEvent.RightClickItem e) -> {
            if (!blocked(e, rule)) return;
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.FAIL);
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (PlayerInteractEvent.RightClickBlock e) -> {
            if (!blocked(e, rule)) return;
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.FAIL);
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (PlayerInteractEvent.EntityInteract e) -> {
            if (!blocked(e, rule)) return;
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.FAIL);
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (PlayerInteractEvent.EntityInteractSpecific e) -> {
            if (!blocked(e, rule)) return;
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.FAIL);
        });
    }

    private static boolean blocked(PlayerInteractEvent e, Predicate<Player> rule) {
        return e.getHand() == InteractionHand.OFF_HAND && rule.test(e.getEntity());
    }
}
