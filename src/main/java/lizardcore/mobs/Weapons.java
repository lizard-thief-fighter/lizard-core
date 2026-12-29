package lizardcore.mobs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lizardcore.FeatureConfig;
import lizardcore.Features;
import lizardcore.LizardCore;
import lizardcore.tweaks.CopperKnife;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class Weapons {
    public record Stash(ItemStack bow, float chance, long readyAt, boolean committed) {
        public static final Codec<Stash> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.OPTIONAL_CODEC.fieldOf("bow").forGetter(Stash::bow),
                Codec.FLOAT.fieldOf("chance").forGetter(Stash::chance),
                Codec.LONG.optionalFieldOf("ready_at", 0L).forGetter(Stash::readyAt),
                Codec.BOOL.optionalFieldOf("committed", false).forGetter(Stash::committed)).apply(i, Stash::new));
    }

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LizardCore.MOD_ID);
    public static final Supplier<AttachmentType<Stash>> STASH = ATTACHMENTS.register("stashed_weapon",
            () -> AttachmentType.builder(() -> new Stash(ItemStack.EMPTY, 0, 0L, false)).serialize(Stash.CODEC).build());

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        if (!Features.on("skeleton_rework") && !Features.on("pillager_rework")) return;
        modBus.addListener(Weapons::onAttributes);
        NeoForge.EVENT_BUS.addListener(Weapons::onJoin);
        NeoForge.EVENT_BUS.addListener(Weapons::onEquipmentChange);
        NeoForge.EVENT_BUS.addListener(Weapons::onTick);
        NeoForge.EVENT_BUS.addListener(Weapons::onHurt);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Weapons::onDeath);
    }

    private static void onAttributes(EntityAttributeModificationEvent e) {
        if (!Features.on("skeleton_rework")) return;
        double health = FeatureConfig.SKELETON_HEALTH.get();
        for (EntityType<? extends LivingEntity> type : List.of(EntityType.SKELETON, EntityType.STRAY, EntityType.BOGGED))
            e.add(type, Attributes.MAX_HEALTH, health);
    }

    private static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof Mob mob) || !Squads.squadMob(mob.getType())) return;
        if (mob instanceof Pillager p) {
            p.goalSelector.removeAllGoals(g -> g instanceof RangedCrossbowAttackGoal);
            p.goalSelector.addGoal(2, new PillagerSquadGoal(p));
            p.goalSelector.addGoal(3, new SniperGoal(p));
            p.goalSelector.addGoal(3, new FlankMeleeGoal(p));
        } else if (mob instanceof PathfinderMob pm) {
            dropVanillaWeaponGoals(pm);
            pm.goalSelector.addGoal(4, new SniperGoal(pm));
            pm.goalSelector.addGoal(4, new SwordGoal(pm, 1.2));
        }
    }

    private static void onEquipmentChange(LivingEquipmentChangeEvent e) {
        if (e.getEntity() instanceof Mob mob && Squads.skeleton(mob.getType())) dropVanillaWeaponGoals(mob);
    }

    private static void dropVanillaWeaponGoals(Mob mob) {
        mob.goalSelector.getAvailableGoals().stream().map(WrappedGoal::getGoal)
                .filter(g -> g instanceof RangedBowAttackGoal || g instanceof MeleeAttackGoal && !(g instanceof SwordGoal))
                .toList().forEach(mob.goalSelector::removeGoal);
    }

    private static Item sword(Mob mob) {
        if (!(mob instanceof Pillager)) return Items.WOODEN_SWORD;
        return CopperKnife.COPPER_KNIFE != null ? CopperKnife.COPPER_KNIFE.get() : Items.STONE_SWORD;
    }

    public static boolean armed(Mob mob) {
        return mob.hasData(STASH);
    }

    public static boolean ready(Mob mob) {
        return !armed(mob) || mob.level().getGameTime() >= mob.getData(STASH).readyAt();
    }

    static void stash(Mob mob, boolean committed) {
        mob.stopUsingItem();
        if (mob.getTarget() instanceof Player) mob.goalSelector.getAvailableGoals().stream()
                .filter(g -> g.isRunning() && g.getGoal() instanceof FleeSunGoal).toList().forEach(WrappedGoal::stop);
        if (mob instanceof CrossbowAttackMob c) c.setChargingCrossbow(false);
        long readyAt = mob.level().getGameTime() + FeatureConfig.SWAP_TICKS.get();
        mob.setData(STASH, new Stash(mob.getMainHandItem().copy(), mob.handDropChances[EquipmentSlot.MAINHAND.getIndex()], readyAt, committed));
        mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(sword(mob)));
        mob.setDropChance(EquipmentSlot.MAINHAND, 0);
    }

    private static void restore(Mob mob) {
        Stash stash = mob.removeData(STASH);
        boolean pickedUp = !mob.getMainHandItem().isEmpty() && mob.handDropChances[EquipmentSlot.MAINHAND.getIndex()] > 0;
        if (stash == null || pickedUp) return;
        mob.setItemSlot(EquipmentSlot.MAINHAND, stash.bow());
        mob.setDropChance(EquipmentSlot.MAINHAND, stash.chance());
    }

    private static boolean lastStand(Mob mob, LivingEntity attacker) {
        return mob instanceof Pillager p && attacker instanceof Player && !p.hasActiveRaid() && Squads.engaged(mob, attacker).size() <= 1;
    }

    private static boolean shouldCommit(Mob mob, LivingEntity target) {
        if (!(mob instanceof Pillager) || !(target instanceof Player) || mob instanceof Raider r && r.hasActiveRaid()) return false;
        List<Mob> engaged = Squads.engaged(mob, target);
        if (engaged.size() < 3) return false;
        int need = engaged.size() / 2 - (int) engaged.stream().filter(m -> !Squads.ranged(m)).count();
        if (need <= 0) return false;
        List<Mob> ranged = engaged.stream().filter(Squads::ranged)
                .sorted(Comparator.comparingDouble(m -> m.distanceToSqr(target))).toList();
        int rank = ranged.indexOf(mob);
        return rank >= 0 && rank < need;
    }

    private static void onTick(EntityTickEvent.Post e) {
        if (!(e.getEntity() instanceof Mob mob) || mob.level().isClientSide || !mob.isAlive() || !Squads.squadMob(mob.getType())) return;
        LivingEntity target = mob.getTarget();
        boolean live = target != null && target.isAlive();
        double dist = live ? mob.distanceToSqr(target) : Double.MAX_VALUE;

        if (armed(mob)) {
            double bowRange = FeatureConfig.SKELETON_BOW_RANGE.get();
            if (!live || !mob.getData(STASH).committed() && dist >= bowRange * bowRange) restore(mob);
            return;
        }
        if (!live || !Squads.ranged(mob) || !(mob instanceof Pillager p)) return;
        double range = FeatureConfig.PILLAGER_SWORD_RANGE.get();
        if (dist <= range * range) {
            if (!PillagerSquadGoal.avoidsMelee(p)) stash(mob, false);
        } else if ((mob.tickCount + mob.getId()) % 10 == 0 && shouldCommit(mob, target)) {
            stash(mob, true);
        }
    }

    private static void onHurt(LivingDamageEvent.Post e) {
        DamageSource source = e.getSource();
        if (!(e.getEntity() instanceof Mob mob) || mob.level().isClientSide || !mob.isAlive() || !Squads.squadMob(mob.getType())) return;
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || source.getEntity() != attacker || source.is(DamageTypeTags.IS_EXPLOSION)) return;
        if (!armed(mob) && !Squads.ranged(mob) || !mob.canAttack(attacker) || mob.isAlliedTo(attacker)) return;
        mob.setTarget(attacker);
        if (mob.getTarget() != attacker) return;
        boolean lastStand = lastStand(mob, attacker);
        if (!armed(mob)) {
            stash(mob, lastStand);
        } else if (lastStand) {
            Stash stash = mob.getData(STASH);
            mob.setData(STASH, new Stash(stash.bow(), stash.chance(), stash.readyAt(), true));
        }
    }

    private static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof Mob mob && !mob.level().isClientSide && armed(mob)) restore(mob);
    }

    private Weapons() {}
}
