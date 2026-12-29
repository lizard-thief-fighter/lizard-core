package lizard_core.mixin.tweaks;

import lizard_core.FeatureConfig;
import lizard_core.tweaks.Fluids;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class FluidClimbingMixin extends LivingEntity {
    @Unique
    private double lizard_core$groundY;
    @Unique
    private boolean lizard_core$jumping;

    protected FluidClimbingMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Inject(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;travel(Lnet/minecraft/world/phys/Vec3;)V"))
    private void lizard_core$sink(Vec3 input, CallbackInfo ci) {
        Vec3 motion = getDeltaMovement();
        if (onGround()) {
            lizard_core$groundY = getY();
            lizard_core$jumping = true;
        } else if (motion.y <= 0.0 || getY() > lizard_core$groundY + Fluids.JUMP_HEIGHT) {
            lizard_core$jumping = false;
        }
        if (lizard_core$jumping || isPassenger() || isAutoSpinAttack() || onClimbable() || ((Player) (Object) this).getAbilities().flying) return;
        double sink = -FeatureConfig.FLUID_SINK_SPEED.get() / 20.0;
        if (motion.y > sink && Fluids.touchesFalling(this)) setDeltaMovement(motion.x, sink, motion.z);
    }
}
