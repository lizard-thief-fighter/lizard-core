package lizard_core.mobs;

import java.util.EnumSet;
import java.util.List;
import lizard_core.FeatureConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.player.Player;
public class PillagerSquadGoal extends Goal {
    private enum Mode { NONE, GATHER, FLEE }

    private record Plan(Mode mode, Mob ally) {
        private static final Plan FIGHT = new Plan(Mode.NONE, null);
    }

    private final Pillager mob;
    private Mode mode = Mode.NONE;
    private Mob ally;
    private int checkTime, gatherTime, unseenTime;

    public PillagerSquadGoal(Pillager mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private static Plan plan(Pillager mob) {
        LivingEntity t = mob.getTarget();
        if (!(t instanceof Player) || !t.isAlive() || mob.hasActiveRaid()) return Plan.FIGHT;
        List<Mob> engaged = Squads.engaged(mob, t);
        if (engaged.size() > 2) return Plan.FIGHT;
        var idle = Squads.idleAlly(mob);
        if (idle.isPresent()) return new Plan(Mode.GATHER, idle.get());
        boolean flees = engaged.size() <= 1 && !mob.hasCustomName() && FeatureConfig.PILLAGER_FLEE.get();
        return flees ? new Plan(Mode.FLEE, null) : Plan.FIGHT;
    }

    public static boolean avoidsMelee(Pillager mob) {
        return plan(mob).mode() != Mode.NONE;
    }

    private void evaluate() {
        Plan plan = Weapons.armed(mob) ? Plan.FIGHT : plan(mob);
        mode = plan.mode();
        ally = plan.ally();
        gatherTime = 0;
        unseenTime = 0;
    }

    @Override
    public boolean canUse() {
        if (--checkTime > 0) return false;
        checkTime = 20;
        evaluate();
        return mode != Mode.NONE;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity t = mob.getTarget();
        if (t == null || !t.isAlive()) return false;
        if (Weapons.armed(mob)) return false;
        if (mode == Mode.FLEE) return true;
        return mode == Mode.GATHER && ally != null && ally.isAlive() && ally.getTarget() == null && gatherTime < 200;
    }

    @Override
    public void start() {
        mob.stopUsingItem();
        mob.setChargingCrossbow(false);
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        mode = Mode.NONE;
        ally = null;
        checkTime = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity t = mob.getTarget();
        if (t == null) return;
        if (mode == Mode.GATHER) {
            gatherTime++;
            mob.getLookControl().setLookAt(ally, 30, 30);
            if (mob.distanceToSqr(ally) <= 16) {
                ally.setTarget(t);
                mode = Mode.NONE;
                checkTime = 0;
                ally = null;
            } else if (gatherTime % 10 == 1) {
                mob.getNavigation().moveTo(ally, 1.1);
            }
        } else if (mode == Mode.FLEE) {
            unseenTime = mob.getSensing().hasLineOfSight(t) ? 0 : unseenTime + 1;
            if (unseenTime >= 40 && FeatureConfig.PILLAGER_DESPAWN.get()) {
                mob.discard();
                return;
            }
            if (mob.getNavigation().isDone()) {
                Vec3 pos = DefaultRandomPos.getPosAway(mob, 16, 7, t.position());
                if (pos != null) mob.getNavigation().moveTo(pos.x, pos.y, pos.z, 1.3);
            }
        }
    }
}
