package lizardcore.mixin.rabbit;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.animal.Rabbit;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.entity.animal.Rabbit$RabbitMoveControl")
public abstract class RabbitMoveControlMixin extends MoveControl {
    @Shadow
    @Final
    private Rabbit rabbit;
    @Shadow
    private double nextJumpSpeed;

    protected RabbitMoveControlMixin(Mob mob) {
        super(mob);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void lizardcore$keepSpeedInAir(CallbackInfo ci) {
        if (rabbit.onGround() && !rabbit.jumping && !((Rabbit.RabbitJumpControl) rabbit.jumpControl).wantJump()) {
            lizardcore$setSpeed(0.0);
        } else if (hasWanted() || operation == MoveControl.Operation.JUMPING) {
            lizardcore$setSpeed(nextJumpSpeed);
        }
        super.tick();
        ci.cancel();
    }

    @Unique
    private void lizardcore$setSpeed(double speed) {
        if (rabbit.getNavigation().speedModifier != speed) rabbit.setSpeedModifier(speed);
    }
}
