package lizard_core.client;

import lizard_core.Features;
import lizard_core.LizardCore;
import lizard_core.tweaks.PortalCompass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class PortalCompassClient {
    private PortalCompassClient() {}

    @SubscribeEvent
    public static void onSetup(FMLClientSetupEvent e) {
        if (!Features.on("portal_compasses")) return;
        e.enqueueWork(() -> ItemProperties.register(Items.COMPASS, ResourceLocation.withDefaultNamespace("angle"),
                new CompassItemPropertyFunction((level, stack, entity) -> target(level, stack))));
    }

    private static GlobalPos target(ClientLevel level, ItemStack stack) {
        LodestoneTracker lodestone = stack.get(DataComponents.LODESTONE_TRACKER);
        if (lodestone != null) return lodestone.target().orElse(null);
        GlobalPos spawn = CompassItem.getSpawnPosition(level);
        if (spawn != null) return spawn;
        var player = Minecraft.getInstance().player;
        return player == null ? null : player.getData(PortalCompass.TARGET).orElse(null);
    }
}
