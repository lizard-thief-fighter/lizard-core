package lizardcore.mixin.rabbit;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Rabbit.class)
public abstract class RabbitMixin extends Animal {
    protected RabbitMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void lizardcore$lookAround(CallbackInfo ci) {
        goalSelector.addGoal(12, new RandomLookAroundGoal(this));
    }

    @Inject(method = "getJumpPower", at = @At("HEAD"), cancellable = true)
    private void lizardcore$jumpPower(CallbackInfoReturnable<Float> cir) {
        float height = lizardcore$climbing() ? 0.5F : moveControl.getSpeedModifier() <= 0.6 ? 0.2F : 0.3F;
        cir.setReturnValue(super.getJumpPower(height / 0.42F));
    }

    @Unique
    private boolean lizardcore$climbing() {
        double step = getY() + 0.5;
        if (horizontalCollision || moveControl.hasWanted() && moveControl.getWantedY() > step) return true;
        Path path = navigation.getPath();
        return path != null && !path.isDone() && path.getNextEntityPos(this).y > step;
    }
}
