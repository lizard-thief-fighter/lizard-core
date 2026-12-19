package lizard_core.mixin.tweaks;

import lizard_core.mobs.MobTweaks;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(AbstractArrow.class)
public abstract class ArrowDamageMixin {
    @ModifyVariable(method = "onHitEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getType()Lnet/minecraft/world/entity/EntityType;", ordinal = 0), ordinal = 0)
    private int lizard_core$fixedDamage(int damage, EntityHitResult hit) {
        return MobTweaks.fixedArrowDamage((AbstractArrow) (Object) this, damage, hit.getEntity());
    }
}
