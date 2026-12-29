package lizardcore.combat;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import lizardcore.FeatureConfig;
import lizardcore.Features;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

public final class EnemyProjectiles {
    private EnemyProjectiles() {}

    public static void register() {
        if (Features.on("projectile_speed")) NeoForge.EVENT_BUS.addListener(EnemyProjectiles::onJoin);
    }

    public static boolean enemyOwned(Entity entity) {
        return entity instanceof Projectile p && p.getOwner() instanceof Enemy && !(p.getOwner() instanceof Player);
    }

    public static double factor() {
        return FeatureConfig.ENEMY_PROJECTILE_SPEED.get();
    }

    private static double playerFactor(Projectile p) {
        if (p instanceof FireworkRocketEntity rocket && rocket.isShotAtAngle()) return FeatureConfig.CROSSBOW_SPEED.get();
        ItemStack weapon = p.getWeaponItem();
        if (!(p instanceof AbstractArrow) || weapon == null) return 1.0;
        if (weapon.getItem() instanceof BowItem) return FeatureConfig.BOW_SPEED.get();
        return weapon.getItem() instanceof CrossbowItem ? FeatureConfig.CROSSBOW_SPEED.get() : 1.0;
    }

    private static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || e.loadedFromDisk() || !(e.getEntity() instanceof Projectile p) || p.isOnPortalCooldown()) return;
        double f = enemyOwned(p) ? factor() : p.getOwner() instanceof Player ? playerFactor(p) : 1.0;
        if (f == 1.0) return;
        p.setDeltaMovement(p.getDeltaMovement().scale(f));
        if (p instanceof AbstractHurtingProjectile h) h.accelerationPower *= f;
    }
}
