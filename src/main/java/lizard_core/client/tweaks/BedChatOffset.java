package lizard_core.client.tweaks;

import lizard_core.Features;
import lizard_core.LizardCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class BedChatOffset {
    private BedChatOffset() {}

    private static final int GAP = 4;

    @SubscribeEvent
    public static void onChat(CustomizeGuiOverlayEvent.Chat event) {
        if (!Features.on("sleep_tips")) return;
        if (!(Minecraft.getInstance().screen instanceof InBedChatScreen)) return;
        int top = Tips.renderedTop();
        if (top >= 0 && event.getPosY() > top - GAP) event.setPosY(top - GAP);
    }
}
