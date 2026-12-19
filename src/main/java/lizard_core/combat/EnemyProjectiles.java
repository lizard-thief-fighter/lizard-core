package lizard_core.combat;

import lizard_core.FeatureConfig;
import lizard_core.Features;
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

    private static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || e.loadedFromDisk() || !enemyOwned(e.getEntity())) return;
        double f = factor();
        if (f == 1.0) return;
        Projectile p = (Projectile) e.getEntity();
        p.setDeltaMovement(p.getDeltaMovement().scale(f));
        if (p instanceof AbstractHurtingProjectile h) h.accelerationPower *= f;
    }
}
