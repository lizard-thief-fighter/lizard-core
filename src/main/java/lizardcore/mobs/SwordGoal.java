package lizardcore.mobs;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;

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

    private void avoidSun(boolean avoid) {
        if (Squads.skeleton(mob.getType()) && mob.getNavigation() instanceof GroundPathNavigation navigation) navigation.setAvoidSun(avoid);
    }

    private boolean shy() {
        return mob.level().isDay() && mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
    }

    @Override
    public void start() {
        avoidSun(shy() && !(mob.getTarget() instanceof Player));
        super.start();
    }

    @Override
    public void tick() {
        avoidSun(shy() && !(mob.getTarget() instanceof Player));
        super.tick();
    }

    @Override
    public void stop() {
        super.stop();
        avoidSun(shy());
    }

    @Override
    protected boolean canPerformAttack(LivingEntity target) {
        return Weapons.ready(mob) && super.canPerformAttack(target);
    }
}
