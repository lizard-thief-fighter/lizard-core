package lizard_core.tweaks;

import lizard_core.FeatureConfig;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;

public final class FallDamage {
    private static final double VANILLA = 3.0;

    private FallDamage() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(FallDamage::onFall);
    }

    private static void onFall(LivingFallEvent e) {
        double extra = FeatureConfig.FALL_DAMAGE_HEIGHT.get() - VANILLA;
        if (extra == 0.0 || e.getEntity().getAttributeBaseValue(Attributes.SAFE_FALL_DISTANCE) != VANILLA) return;
        e.setDistance((float) Math.max(0.0, e.getDistance() - extra));
    }
}
