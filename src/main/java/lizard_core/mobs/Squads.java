package lizard_core.mobs;

import java.util.Comparator;
import lizard_core.Features;
import lizard_core.LizardCore;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Squads {
    public static final TagKey<EntityType<?>> SKELETONS = TagKey.create(Registries.ENTITY_TYPE, LizardCore.id("skeleton_rework"));
    public static final TagKey<EntityType<?>> PILLAGERS = TagKey.create(Registries.ENTITY_TYPE, LizardCore.id("pillager_rework"));

    public static boolean skeleton(EntityType<?> type) {
        return Features.on("skeleton_rework") && type.is(SKELETONS);
    }

    public static boolean pillager(EntityType<?> type) {
        return Features.on("pillager_rework") && type.is(PILLAGERS);
    }

    public static boolean squadMob(EntityType<?> type) {
        return skeleton(type) || pillager(type);
    }
    public static boolean allies(Entity a, Entity b) {
        return a instanceof AbstractSkeleton ? b instanceof AbstractSkeleton : a instanceof Pillager && b instanceof Pillager;
    }

    public static boolean ranged(Mob mob) {
        return mob.getMainHandItem().getItem() instanceof ProjectileWeaponItem;
    }
    public static AABB area(Mob mob) {
        ChunkPos c = mob.chunkPosition();
        return new AABB(c.getMinBlockX() - 16, mob.getY() - 24, c.getMinBlockZ() - 16,
                c.getMaxBlockX() + 17, mob.getY() + 24, c.getMaxBlockZ() + 17);
    }

    public static List<Mob> engaged(Mob mob, LivingEntity target) {
        return mob.level().getEntitiesOfClass(Mob.class, area(mob),
                m -> m.isAlive() && squadMob(m.getType()) && allies(mob, m) && m.getTarget() == target);
    }

    public static Optional<Mob> idleAlly(Mob mob) {
        return mob.level().getEntitiesOfClass(Mob.class, area(mob),
                        m -> m != mob && m.isAlive() && squadMob(m.getType()) && allies(mob, m) && m.getTarget() == null && !m.isNoAi())
                .stream().min(Comparator.comparingDouble(mob::distanceToSqr));
    }
    public static Vec3 front(Mob mob, LivingEntity target) {
        List<Mob> front = mob.level().getEntitiesOfClass(Mob.class, area(mob), m -> m != mob && m.isAlive() && m.getTarget() == target
                && (m instanceof Vindicator || m instanceof Ravager || m instanceof Pillager && ranged(m)));
        if (front.isEmpty()) return null;
        Vec3 sum = Vec3.ZERO;
        for (Mob m : front) sum = sum.add(m.position());
        return sum.scale(1.0 / front.size());
    }

    public static boolean clearShot(Mob mob, LivingEntity target) {
        Vec3 from = mob.getEyePosition(), to = target.getBoundingBox().getCenter();
        return mob.level().getEntitiesOfClass(Mob.class, new AABB(from, to).inflate(1),
                m -> m != mob && allies(mob, m) && m.getBoundingBox().inflate(0.3).clip(from, to).isPresent()).isEmpty();
    }

    private Squads() {}
}
