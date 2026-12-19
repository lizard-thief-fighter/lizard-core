package lizard_core.client;

import lizard_core.LizardCore;
import lizard_core.mobs.Spiders;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class MobRenderers {
    private MobRenderers() {}

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(Spiders.WEB_SHOT.get(), ThrownItemRenderer::new);
    }
}
