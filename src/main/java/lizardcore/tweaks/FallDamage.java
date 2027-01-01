package lizardcore.tweaks;

import lizardcore.FeatureConfig;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

public final class FallDamage {
    private static final double VANILLA = 3.0;

    private FallDamage() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(FallDamage::onAttributes);
    }

    private static void onAttributes(EntityAttributeModificationEvent e) {
        double height = FeatureConfig.FALL_DAMAGE_HEIGHT.get();
        for (var type : e.getTypes()) {
            var defaults = DefaultAttributes.getSupplier(type);
            if (defaults != null && defaults.hasAttribute(Attributes.SAFE_FALL_DISTANCE) && defaults.getBaseValue(Attributes.SAFE_FALL_DISTANCE) == VANILLA)
                e.add(type, Attributes.SAFE_FALL_DISTANCE, height);
        }
    }
}
