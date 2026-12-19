package lizard_core.mobs;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.player.Player;
public class PillagerSquadGoal extends Goal {
    private enum Mode { NONE, GATHER, FLEE }

    private final Pillager mob;
    private Mode mode = Mode.NONE;
    private Mob ally;
    private int checkTime, gatherTime, unseenTime;

    public PillagerSquadGoal(Pillager mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private void evaluate() {
        LivingEntity t = mob.getTarget();
        mode = Mode.NONE;
        ally = null;
        if (!(t instanceof Player) || !t.isAlive() || mob.hasActiveRaid()) return;
        List<Mob> engaged = Squads.engaged(mob, t);
        if (engaged.size() > 2) return;
        if (Weapons.armed(mob)) return;
        var idle = Squads.idleAlly(mob);
        if (idle.isPresent()) {
            ally = idle.get();
            mode = Mode.GATHER;
            gatherTime = 0;
        } else if (engaged.size() <= 1 && !mob.hasCustomName() && lizard_core.FeatureConfig.PILLAGER_FLEE.get()) {
            mode = Mode.FLEE;
            unseenTime = 0;
        }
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
        if (mode == Mode.FLEE) return true;
        return mode == Mode.GATHER && !Weapons.armed(mob) && ally != null && ally.isAlive() && ally.getTarget() == null && gatherTime < 200;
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
            if (unseenTime >= 40 && lizard_core.FeatureConfig.PILLAGER_DESPAWN.get()) {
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
