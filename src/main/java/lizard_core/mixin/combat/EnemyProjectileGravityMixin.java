package lizard_core.mixin.combat;

import lizard_core.combat.EnemyProjectiles;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EnemyProjectileGravityMixin {
    @Inject(method = "getGravity", at = @At("RETURN"), cancellable = true)
    private void lizard_core$enemyGravity(CallbackInfoReturnable<Double> cir) {
        if (cir.getReturnValueD() == 0.0 || !EnemyProjectiles.enemyOwned((Entity) (Object) this)) return;
        double f = EnemyProjectiles.factor();
        cir.setReturnValue(cir.getReturnValueD() * f * f);
    }
}
