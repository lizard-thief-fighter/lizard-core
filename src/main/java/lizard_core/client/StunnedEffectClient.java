package lizard_core.client;

import lizard_core.LizardCore;
import lizard_core.combat.Parrying;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class StunnedEffectClient {
    private StunnedEffectClient() {}

    @SubscribeEvent
    public static void onExtensions(RegisterClientExtensionsEvent e) {
        e.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean isVisibleInInventory(net.minecraft.world.effect.MobEffectInstance instance) {
                return false;
            }

            @Override
            public boolean isVisibleInGui(net.minecraft.world.effect.MobEffectInstance instance) {
                return false;
            }
        }, Parrying.STUNNED.get());
    }
}
