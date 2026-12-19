package lizard_core.mixin.tweaks;

import lizard_core.mobs.Squads;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSkeleton.class)
public abstract class SkeletonBowGoalMixin {
    @Shadow
    @Final
    private RangedBowAttackGoal<AbstractSkeleton> bowGoal;

    @Inject(method = "reassessWeaponGoal", at = @At("TAIL"))
    private void lizard_core$dropBowGoal(CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        if (self.level() != null && !self.level().isClientSide && Squads.skeleton(self.getType())) self.goalSelector.removeGoal(bowGoal);
    }
}
