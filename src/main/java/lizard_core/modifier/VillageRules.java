package lizard_core.modifier;

import lizard_core.modifier.WorldModifiers.Villages;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

public final class VillageRules {
    public static final TagKey<Structure> VILLAGES = tag("villages");
    public static final TagKey<Structure> ABANDONED_VILLAGES = tag("abandoned_villages");
    public static final TagKey<Structure> ILLAGER_STRUCTURES = tag("illager_structures");

    private static final int ABANDONED_PERCENT = 20;

    private VillageRules() {}

    private static TagKey<Structure> tag(String path) {
        return TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("lizard_core", path));
    }

    public static boolean blocked(Holder<Structure> structure) {
        Villages v = WorldModifiers.activeVillages();
        if (v == Villages.BUSTLING) return false;
        return structure.is(ILLAGER_STRUCTURES) || (v == Villages.LONELY && structure.is(VILLAGES));
    }

    public static boolean allowStructure(Holder<Structure> structure, long seed, int chunkX, int chunkZ) {
        if (blocked(structure)) return false;
        if (WorldModifiers.activeVillages() == Villages.LONELY && structure.is(ABANDONED_VILLAGES)) {
            long h = seed ^ (chunkX * 341873128712L + chunkZ * 132897987541L);
            h ^= h >>> 33;
            h *= 0xff51afd7ed558ccdL;
            h ^= h >>> 33;
            return Math.floorMod(h, 100) < ABANDONED_PERCENT;
        }
        return true;
    }

    public static boolean allowEntity(EntityType<?> type) {
        Villages v = WorldModifiers.activeVillages();
        if (v == Villages.BUSTLING) return true;
        if (type.is(EntityTypeTags.RAIDERS)) return false;
        return v != Villages.LONELY || (type != EntityType.VILLAGER && type != EntityType.WANDERING_TRADER);
    }

    public static void onEntityJoin(EntityJoinLevelEvent e) {
        if (e.loadedFromDisk() || !(e.getLevel() instanceof ServerLevel level)) return;
        Entity entity = e.getEntity();
        if (!allowEntity(entity.getType())) {
            e.setCanceled(true);
        } else if (entity instanceof ZombieVillager zv && WorldModifiers.activeVillages() == Villages.LONELY) {
            e.setCanceled(true);
            level.getServer().execute(() -> {
                Zombie z = EntityType.ZOMBIE.create(level);
                if (z == null) return;
                z.moveTo(zv.getX(), zv.getY(), zv.getZ(), zv.getYRot(), zv.getXRot());
                z.setBaby(zv.isBaby());
                if (zv.isPersistenceRequired()) z.setPersistenceRequired();
                level.addFreshEntity(z);
            });
        }
    }
}
