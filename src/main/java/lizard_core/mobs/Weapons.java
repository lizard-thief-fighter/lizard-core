package lizard_core.mobs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lizard_core.FeatureConfig;
import lizard_core.Features;
import lizard_core.LizardCore;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class Weapons {
    public record Stash(ItemStack bow, float chance, int draw, boolean committed) {
        public static final Codec<Stash> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.OPTIONAL_CODEC.fieldOf("bow").forGetter(Stash::bow),
                Codec.FLOAT.fieldOf("chance").forGetter(Stash::chance),
                Codec.INT.fieldOf("draw").forGetter(Stash::draw),
                Codec.BOOL.optionalFieldOf("committed", false).forGetter(Stash::committed)).apply(i, Stash::new));
    }

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LizardCore.MOD_ID);
    public static final Supplier<AttachmentType<Stash>> STASH = ATTACHMENTS.register("stashed_weapon",
            () -> AttachmentType.builder(() -> new Stash(ItemStack.EMPTY, 0, 0, false)).serialize(Stash.CODEC).build());

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        if (!Features.on("skeleton_rework") && !Features.on("pillager_rework")) return;
        modBus.addListener(Weapons::onAttributes);
        NeoForge.EVENT_BUS.addListener(Weapons::onJoin);
        NeoForge.EVENT_BUS.addListener(Weapons::onTick);
        NeoForge.EVENT_BUS.addListener(Weapons::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(Weapons::onDrops);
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
            pm.goalSelector.addGoal(4, new SniperGoal(pm));
        }
    }

    private static Item sword(Mob mob) {
        if (mob instanceof Pillager) return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("farmersdelight:iron_knife")).orElse(Items.IRON_SWORD);
        return Items.STONE_SWORD;
    }

    private static double swordRange(Mob mob) {
        return mob instanceof Pillager ? FeatureConfig.PILLAGER_SWORD_RANGE.get() : FeatureConfig.SKELETON_SWORD_RANGE.get();
    }

    public static boolean armed(Mob mob) {
        return mob.hasData(STASH);
    }

    private static void stash(Mob mob, boolean committed) {
        mob.stopUsingItem();
        if (mob instanceof CrossbowAttackMob c) c.setChargingCrossbow(false);
        ItemStack main = mob.getMainHandItem();
        mob.setData(STASH, new Stash(main.copy(), ((lizard_core.mixin.MobDropChanceAccessor) mob).lizard_core$handDropChances()[EquipmentSlot.MAINHAND.getIndex()], FeatureConfig.SWAP_TICKS.get(), committed));
        mob.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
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
        if (!(e.getEntity() instanceof Mob mob) || mob.level().isClientSide || !Squads.squadMob(mob.getType())) return;
        LivingEntity target = mob.getTarget();
        boolean live = target != null && target.isAlive();
        double dist = live ? mob.distanceToSqr(target) : Double.MAX_VALUE;
        ItemStack main = mob.getMainHandItem();

        if (!mob.hasData(STASH)) {
            if (!Squads.ranged(mob) || !live) return;
            double range = swordRange(mob);
            if (dist <= range * range) {
                if (!(mob instanceof Pillager) && mob.isUsingItem()) return;
                stash(mob, false);
            } else if ((mob.tickCount + mob.getId()) % 10 == 0 && shouldCommit(mob, target)) {
                stash(mob, true);
            }
            return;
        }

        Stash stash = mob.getData(STASH);
        double bowRange = FeatureConfig.SKELETON_BOW_RANGE.get();
        if (!live || !stash.committed() && dist > bowRange * bowRange) {
            mob.removeData(STASH);
            if (!main.isEmpty() && !main.is(sword(mob))) return;
            mob.setItemSlot(EquipmentSlot.MAINHAND, stash.bow());
            mob.setDropChance(EquipmentSlot.MAINHAND, stash.chance());
        } else if (stash.draw() > 0) {
            int draw = stash.draw() - 1;
            mob.setData(STASH, new Stash(stash.bow(), stash.chance(), draw, stash.committed()));
            if (draw == 0) {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(sword(mob)));
                mob.setDropChance(EquipmentSlot.MAINHAND, 0);
            }
        }
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent e) {
        if (e.getSource().getDirectEntity() instanceof Mob m && Squads.squadMob(m.getType()) && m.hasData(STASH) && m.getData(STASH).draw() > 0)
            e.setCanceled(true);
    }

    private static void onDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof Mob mob) || !Squads.squadMob(mob.getType()) || !mob.hasData(STASH)) return;
        Stash stash = mob.getData(STASH);
        ItemStack bow = stash.bow().copy();
        var random = mob.getRandom();
        if (!bow.isEmpty() && (e.isRecentlyHit() || stash.chance() > 1) && random.nextFloat() < stash.chance()) {
            if (stash.chance() <= 1 && bow.isDamageableItem()) {
                int max = bow.getMaxDamage();
                bow.setDamageValue(max - random.nextInt(1 + random.nextInt(Math.max(max - 3, 1))));
            }
            ItemEntity item = new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(), bow);
            item.setDefaultPickUpDelay();
            e.getDrops().add(item);
        }
    }

    private Weapons() {}
}
