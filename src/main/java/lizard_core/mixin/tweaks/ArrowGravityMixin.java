package lizard_core.mixin.tweaks;

import lizard_core.FeatureConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractArrow.class)
public abstract class ArrowGravityMixin {
    @Inject(method = "getDefaultGravity", at = @At("RETURN"), cancellable = true)
    private void lizard_core$sniping(CallbackInfoReturnable<Double> cir) {
        AbstractArrow self = (AbstractArrow) (Object) this;
        if (self instanceof ThrownTrident) return;
        Entity owner = self.getOwner();
        if (owner == null) return;
        double factor = owner instanceof Player ? FeatureConfig.SNIPING_PLAYER.get() : FeatureConfig.SNIPING_MOB.get();
        cir.setReturnValue(cir.getReturnValue() * factor);
    }
}
