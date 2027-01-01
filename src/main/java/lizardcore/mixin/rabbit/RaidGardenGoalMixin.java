package lizardcore.mixin.rabbit;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CarrotBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.entity.animal.Rabbit$RaidGardenGoal")
public abstract class RaidGardenGoalMixin extends MoveToBlockGoal {
    @Shadow
    @Final
    private Rabbit rabbit;
    @Shadow
    private boolean wantsToRaid;
    @Shadow
    private boolean canRaid;
    @Unique
    private int lizardcore$landingTicks;

    protected RaidGardenGoalMixin(PathfinderMob mob, double speed, int range) {
        super(mob, speed, range);
    }

    @Override
    protected void moveMobToBlock() {
        mob.getNavigation().moveTo(blockPos.getX() + 0.5, blockPos.getY() + 1.0, blockPos.getZ() + 0.5, 0, speedModifier);
    }

    @Override
    protected boolean findNearestBlock() {
        canRaid = super.findNearestBlock();
        return canRaid;
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/goal/MoveToBlockGoal;tick()V"))
    private void lizardcore$moveIntoCrop(MoveToBlockGoal goal) {
        if (getMoveToTarget().closerToCenterThan(mob.position(), acceptedDistance())) {
            reachedTarget = true;
            tryTicks--;
            return;
        }
        reachedTarget = false;
        tryTicks++;
        if (shouldRecalculatePath()) moveMobToBlock();
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/Rabbit;level()Lnet/minecraft/world/level/Level;"), cancellable = true)
    private void lizardcore$landFirst(CallbackInfo ci) {
        if (lizardcore$landingTicks == 0) mob.getNavigation().stop();
        if (rabbit.jumping && lizardcore$landingTicks < 100) {
            lizardcore$landingTicks++;
            ci.cancel();
            return;
        }
        lizardcore$landingTicks = 0;
    }

    @Inject(method = "isValidTarget", at = @At("HEAD"), cancellable = true)
    private void lizardcore$keepTarget(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(wantsToRaid && level.getBlockState(pos).getBlock() instanceof FarmBlock && lizardcore$ripe(level.getBlockState(pos.above())));
    }

    @Unique
    private static boolean lizardcore$ripe(BlockState state) {
        return state.getBlock() instanceof CarrotBlock carrots && carrots.isMaxAge(state);
    }
}
