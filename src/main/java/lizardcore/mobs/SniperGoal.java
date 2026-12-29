package lizardcore.mobs;

import java.util.EnumSet;
import lizardcore.FeatureConfig;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
public class SniperGoal extends Goal {
    private static final double RANGE = 15, SAFE = 12;
    private static final int REACT = 10;
    private enum Mode { SHOOT, BACKOFF, REPOSITION }

    private final PathfinderMob mob;
    private Mode mode = Mode.SHOOT;
    private int seeTime, attackTime, closeTime, pathDelay, moveTime, fireDelay, shots;

    public SniperGoal(PathfinderMob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean crossbow() {
        return mob.getMainHandItem().getItem() instanceof CrossbowItem;
    }

    @Override
    public boolean canUse() {
        LivingEntity t = mob.getTarget();
        if (t == null || !t.isAlive()) shots = 0;
        return t != null && t.isAlive() && Squads.ranged(mob) && mob instanceof RangedAttackMob;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        mob.setAggressive(true);
        mode = Mode.SHOOT;
        attackTime = 10;
    }

    @Override
    public void stop() {
        mob.setAggressive(false);
        seeTime = closeTime = 0;
        mob.getNavigation().stop();
        if (mob.isUsingItem()) {
            mob.stopUsingItem();
            if (mob instanceof CrossbowAttackMob c) c.setChargingCrossbow(false);
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private boolean moveTo(Vec3 pos, double speed) {
        return pos != null && mob.getNavigation().moveTo(pos.x, pos.y, pos.z, speed);
    }
    private boolean sidestep(LivingEntity t) {
        Vec3 to = t.position().subtract(mob.position());
        Vec3 side = new Vec3(-to.z, 0, to.x).normalize();
        double step = 3 + mob.getRandom().nextInt(3);
        int sign = mob.getRandom().nextBoolean() ? 1 : -1;
        return moveTo(mob.position().add(side.scale(step * sign)), 1.0) || moveTo(mob.position().add(side.scale(-step * sign)), 1.0);
    }
    private boolean reposition(LivingEntity t) {
        var r = mob.getRandom();
        double dx = Math.signum(t.getX() - mob.getX()) * (RANGE / 2 + r.nextInt((int) (RANGE / 2)));
        double dz = Math.signum(t.getZ() - mob.getZ()) * (RANGE / 2 + r.nextInt((int) (RANGE / 2)));
        if (r.nextInt(3) == 0) { if (r.nextBoolean()) dx = -dx; else dz = -dz; }
        return moveTo(new Vec3(t.getX() - dx, mob.getY(), t.getZ() - dz), 1.0);
    }

    private void halt() {
        if (mob.isUsingItem() && !crossbow()) mob.stopUsingItem();
    }

    @Override
    public void tick() {
        LivingEntity t = mob.getTarget();
        if (t == null) return;
        double d = mob.distanceToSqr(t);
        boolean seen = mob.getSensing().hasLineOfSight(t);
        seeTime = seen ? Math.max(1, seeTime + 1) : Math.min(-1, seeTime - 1);
        mob.getLookControl().setLookAt(t, 30, 30);

        double close = Squads.skeleton(mob.getType()) ? FeatureConfig.SKELETON_FLEE_RANGE.get() : 0;
        closeTime = d <= close * close ? closeTime + 1 : 0;
        if (mode == Mode.BACKOFF) {
            if (d >= SAFE * SAFE || mob.getNavigation().isDone()) mode = Mode.SHOOT;
            else { halt(); return; }
        }
        if (closeTime >= REACT && mode != Mode.BACKOFF) {
            if (moveTo(DefaultRandomPos.getPosAway(mob, 16, 7, t.position()), 1.25)) {
                mode = Mode.BACKOFF;
                halt();
                return;
            }
        }

        boolean clear = seen && Squads.clearShot(mob, t);
        if (mode == Mode.REPOSITION && (mob.getNavigation().isDone() || ++moveTime > 100)) mode = Mode.SHOOT;
        if (mode == Mode.SHOOT) {
            if (d > RANGE * RANGE || seeTime < 5) {
                if (--pathDelay <= 0) {
                    mob.getNavigation().moveTo(t, 1.0);
                    pathDelay = 10;
                }
            } else if (!clear && seen) {
                if (sidestep(t)) { mode = Mode.REPOSITION; moveTime = 0; }
            } else {
                mob.getNavigation().stop();
            }
        }

        boolean fired = crossbow() ? tickCrossbow(t, clear) : tickBow(t, clear);
        if (fired && ++shots >= (crossbow() ? FeatureConfig.PILLAGER_ARROWS : FeatureConfig.SKELETON_ARROWS).get()) {
            shots = 0;
            Weapons.stash(mob, true);
            return;
        }
        if (fired && mob.getRandom().nextInt(4) == 0 && reposition(t)) { mode = Mode.REPOSITION; moveTime = 0; }
    }

    private int interval() {
        int i = mob.level().getDifficulty() == Difficulty.HARD ? 20 : 40;
        return mob.getType() == EntityType.BOGGED ? i + 30 : i;
    }

    private boolean tickBow(LivingEntity t, boolean clear) {
        if (mob.isUsingItem()) {
            if (seeTime < -60) mob.stopUsingItem();
            else if (clear && mob.getTicksUsingItem() >= 20) {
                int used = mob.getTicksUsingItem();
                mob.stopUsingItem();
                ((RangedAttackMob) mob).performRangedAttack(t, BowItem.getPowerForTime(used));
                attackTime = interval();
                return true;
            }
        } else if (--attackTime <= 0 && seeTime >= -60) {
            mob.startUsingItem(ProjectileUtil.getWeaponHoldingHand(mob, i -> i instanceof BowItem));
        }
        return false;
    }

    private boolean tickCrossbow(LivingEntity t, boolean clear) {
        ItemStack stack = mob.getMainHandItem();
        CrossbowAttackMob c = (CrossbowAttackMob) mob;
        if (CrossbowItem.isCharged(stack)) {
            if (fireDelay > 0) fireDelay--;
            else if (clear) {
                ((RangedAttackMob) mob).performRangedAttack(t, 1.0f);
                return true;
            }
        } else if (mob.isUsingItem()) {
            if (mob.getTicksUsingItem() >= CrossbowItem.getChargeDuration(mob.getUseItem(), mob)) {
                mob.releaseUsingItem();
                c.setChargingCrossbow(false);
                fireDelay = 20 + mob.getRandom().nextInt(20);
            }
        } else if (seeTime > 0 || mode != Mode.SHOOT) {
            mob.startUsingItem(ProjectileUtil.getWeaponHoldingHand(mob, i -> i instanceof CrossbowItem));
            c.setChargingCrossbow(true);
        }
        return false;
    }
}
