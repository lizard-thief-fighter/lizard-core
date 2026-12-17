package lizard_core.client;

import lizard_core.Features;
import lizard_core.LizardCore;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

import java.lang.reflect.Field;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class ClientLeaks {
    private ClientLeaks() {}

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        if (!Features.on("leak_fixes")) return;
        if (!ModList.get().isLoaded("nomansland")) return;
        try {
            Object handler = Class.forName("com.farcr.nomansland.client.ambience.AmbienceHandler").getField("FOG_MODIFIER_HANDLER").get(null);
            Field context = handler.getClass().getDeclaredField("context");
            context.setAccessible(true);
            Object ctx = context.get(handler);
            Field level = ctx.getClass().getDeclaredField("level");
            level.setAccessible(true);
            level.set(ctx, null);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
        }
    }
}
