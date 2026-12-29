package lizard_core.mobs;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class SwordGoal extends MeleeAttackGoal {
    public SwordGoal(PathfinderMob mob, double speed) {
        super(mob, speed, true);
    }

    @Override
    public boolean canUse() {
        return !Squads.ranged(mob) && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !Squads.ranged(mob) && super.canContinueToUse();
    }

    @Override
    protected boolean canPerformAttack(LivingEntity target) {
        return Weapons.ready(mob) && super.canPerformAttack(target);
    }
}
