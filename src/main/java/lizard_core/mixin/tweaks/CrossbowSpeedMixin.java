package lizard_core.mixin.tweaks;

import lizard_core.FeatureConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CrossbowItem.class)
public abstract class CrossbowSpeedMixin {
    @ModifyVariable(method = "performShooting", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float lizard_core$crossbowSpeed(float speed, Level level, LivingEntity shooter, InteractionHand hand, ItemStack weapon, float originalSpeed, float spread, LivingEntity target) {
        return shooter instanceof Player ? speed * FeatureConfig.CROSSBOW_SPEED.get().floatValue() : speed;
    }
}
