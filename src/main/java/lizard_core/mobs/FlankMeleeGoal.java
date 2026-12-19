package lizard_core.mobs;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.phys.Vec3;
public class FlankMeleeGoal extends MeleeAttackGoal {
    private static final double ENGAGE = 4;
    private int repath;

    public FlankMeleeGoal(PathfinderMob mob) {
        super(mob, 1.1, true);
    }

    @Override
    public boolean canUse() {
        return !mob.getMainHandItem().isEmpty() && !Squads.ranged(mob) && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.getMainHandItem().isEmpty() && !Squads.ranged(mob) && super.canContinueToUse();
    }

    @Override
    public void tick() {
        LivingEntity t = mob.getTarget();
        if (t != null && mob.distanceToSqr(t) > ENGAGE * ENGAGE) {
            Vec3 front = Squads.front(mob, t);
            if (front != null) {
                mob.getLookControl().setLookAt(t, 30, 30);
                if (--repath <= 0) {
                    repath = 10;
                    Vec3 dir = front.subtract(t.position()).multiply(1, 0, 1);
                    if (dir.lengthSqr() < 0.01) dir = t.getLookAngle().multiply(1, 0, 1);
                    double angle = Math.toRadians(110 + (mob.getId() * 7 % 40)) * (mob.getId() % 2 == 0 ? 1 : -1);
                    Vec3 spot = t.position().add(dir.normalize().yRot((float) angle).scale(3));
                    if (!mob.getNavigation().moveTo(spot.x, spot.y, spot.z, 1.1)) super.tick();
                }
                return;
            }
        }
        super.tick();
    }
}
