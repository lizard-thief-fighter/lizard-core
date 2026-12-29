package lizardcore.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import lizardcore.FeatureConfig;
import lizardcore.Features;
import lizardcore.LizardCore;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class MobTweaks {
    private MobTweaks() {}

    public static final TagKey<EntityType<?>> NO_BABIES = TagKey.create(Registries.ENTITY_TYPE, LizardCore.id("no_babies"));
    public static final TagKey<EntityType<?>> NO_EQUIPMENT_DROPS = TagKey.create(Registries.ENTITY_TYPE, LizardCore.id("no_equipment_drops"));
    public static final TagKey<Item> DROPS_NORMAL_ARROW = TagKey.create(Registries.ITEM, LizardCore.id("drops_normal_arrow"));

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LizardCore.MOD_ID);
    private static final Supplier<AttachmentType<List<ItemStack>>> STUCK_ARROWS = ATTACHMENTS.register("stuck_arrows", () -> AttachmentType.<List<ItemStack>>builder(() -> new ArrayList<>()).build());

    public static void register(net.neoforged.bus.api.IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        if (Features.on("no_nether_portals")) NeoForge.EVENT_BUS.addListener((BlockEvent.PortalSpawnEvent e) -> e.setCanceled(true));
        if (Features.on("adults_only") || Features.on("loot_tables")) NeoForge.EVENT_BUS.addListener(MobTweaks::onJoin);
        if (Features.on("arrow_drops")) {
            NeoForge.EVENT_BUS.addListener(MobTweaks::onArrowHit);
            NeoForge.EVENT_BUS.addListener(MobTweaks::onDrops);
        }
        if (Features.on("creeper_rework")) NeoForge.EVENT_BUS.addListener(MobTweaks::onExplosion);
        if (Features.on("bow_draw")) NeoForge.EVENT_BUS.addListener(MobTweaks::onArrowLoose);
    }

    private static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof Mob mob)) return;
        if (Features.on("adults_only") && mob.isBaby() && mob.getType().is(NO_BABIES)) mob.setBaby(false);
        if (Features.on("loot_tables") && mob.getType().is(NO_EQUIPMENT_DROPS)) {
            for (EquipmentSlot slot : EquipmentSlot.values()) mob.setDropChance(slot, 0.0F);
        }
    }

    private static void onArrowHit(ProjectileImpactEvent e) {
        if (!(e.getProjectile() instanceof AbstractArrow arrow) || arrow.level().isClientSide()) return;
        if (arrow.pickup != AbstractArrow.Pickup.ALLOWED) return;
        if (!(e.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity target) || target instanceof Player) return;
        ItemStack stack = arrow.getPickupItemStackOrigin();
        if (stack.getItem() instanceof ArrowItem || stack.is(ItemTags.ARROWS)) target.getData(STUCK_ARROWS).add(stack.copyWithCount(1));
    }

    private static void onDrops(LivingDropsEvent e) {
        LivingEntity entity = e.getEntity();
        if (!entity.hasData(STUCK_ARROWS)) return;
        double chance = FeatureConfig.ARROW_DROP_CHANCE.get();
        for (ItemStack stack : entity.getData(STUCK_ARROWS)) {
            if (entity.getRandom().nextDouble() >= chance) continue;
            ItemStack drop = stack.is(DROPS_NORMAL_ARROW) ? new ItemStack(Items.ARROW) : stack.copy();
            e.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), drop));
        }
        entity.removeData(STUCK_ARROWS);
    }

    private static void onExplosion(ExplosionEvent.Detonate e) {
        if (!(e.getExplosion().getDirectSourceEntity() instanceof Creeper) || !(e.getLevel() instanceof ServerLevel level)) return;
        e.getAffectedBlocks().clear();
        double coverage = FeatureConfig.CREEPER_LICHEN_COVERAGE.get();
        if (coverage <= 0) return;
        MultifaceBlock lichen = (MultifaceBlock) Blocks.GLOW_LICHEN;
        BlockPos center = BlockPos.containing(e.getExplosion().center());
        int radius = Math.max(1, (int) Math.ceil(e.getExplosion().radius()));
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            if (pos.distSqr(center) > (double) radius * radius) continue;
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && !state.is(Blocks.GLOW_LICHEN)) continue;
            boolean changed = false;
            for (Direction dir : Direction.values()) {
                if (level.random.nextDouble() >= coverage) continue;
                BlockState placed = lichen.getStateForPlacement(state, level, pos, dir);
                if (placed != null) {
                    state = placed;
                    changed = true;
                }
            }
            if (changed) level.setBlock(pos.immutable(), state, 3);
        }
    }

    public record BowShot(float spread, boolean crit) {}

    public static final ThreadLocal<BowShot> BOW_SHOT = new ThreadLocal<>();

    private static void onArrowLoose(ArrowLooseEvent e) {
        if (!(e.getBow().getItem() instanceof net.minecraft.world.item.BowItem)) return;
        int charge = e.getCharge();
        if (charge < FeatureConfig.BOW_MIN_DRAW_TICKS.get()) {
            e.setCanceled(true);
            return;
        }
        int full = 20;
        if (charge < full) {
            BOW_SHOT.set(new BowShot(FeatureConfig.BOW_EARLY_SPREAD.get().floatValue(), false));
            return;
        }
        int over = charge - full - FeatureConfig.BOW_GRACE_TICKS.get();
        if (over <= 0) {
            BOW_SHOT.set(new BowShot(0.0F, true));
            return;
        }
        float spread = (float) Math.min(FeatureConfig.BOW_MAX_SPREAD.get(), over * FeatureConfig.BOW_SPREAD_PER_TICK.get());
        BOW_SHOT.set(new BowShot(spread, false));
    }

    public static int fixedArrowDamage(AbstractArrow arrow, int vanilla, net.minecraft.world.entity.Entity target) {
        if (!Features.on("arrow_damage")) return vanilla;
        ItemStack weapon = arrow.getWeaponItem();
        if (weapon == null) return vanilla;
        if (!(arrow.getOwner() instanceof Player) && !FeatureConfig.ARROW_DAMAGE_MOBS.get()) return vanilla;
        int base;
        if (weapon.getItem() instanceof net.minecraft.world.item.CrossbowItem) base = FeatureConfig.CROSSBOW_DAMAGE.get();
        else if (weapon.getItem() instanceof net.minecraft.world.item.BowItem) base = arrow.isCritArrow() ? FeatureConfig.BOW_CRIT_DAMAGE.get() : FeatureConfig.BOW_DAMAGE.get();
        else return vanilla;
        double bonus = 0;
        if (arrow.level() instanceof ServerLevel level) {
            var source = arrow.damageSources().arrow(arrow, arrow.getOwner() != null ? arrow.getOwner() : arrow);
            bonus = net.minecraft.world.item.enchantment.EnchantmentHelper.modifyDamage(level, weapon, target, source, (float) arrow.getBaseDamage()) - arrow.getBaseDamage();
        }
        return base + (int) Math.ceil(Math.max(0, bonus) * 3.0);
    }
}
