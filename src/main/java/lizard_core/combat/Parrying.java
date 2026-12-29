package lizard_core.combat;

import java.util.function.Supplier;
import lizard_core.FeatureConfig;
import lizard_core.Features;
import lizard_core.LizardCore;
import lizard_core.mobs.WebShot;
import lizard_core.tweaks.HandRules;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class Parrying {
    public static final TagKey<Item> PARRY_MELEE = TagKey.create(Registries.ITEM, LizardCore.id("parry_melee"));
    public static final TagKey<Item> PARRY_MISSILE = TagKey.create(Registries.ITEM, LizardCore.id("parry_missile"));
    public static final TagKey<Item> CAN_JUMP_CRIT = TagKey.create(Registries.ITEM, LizardCore.id("can_jump_crit"));
    public static final TagKey<Item> CAN_PARRY_CRIT = TagKey.create(Registries.ITEM, LizardCore.id("can_parry_crit"));

    private static final int BLOCK_DURATION = 72000;
    private static final float PARRY_PITCH = 0.7F;

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, LizardCore.MOD_ID);
    public static final DeferredHolder<MobEffect, MobEffect> STUNNED = EFFECTS.register("stunned", id -> new MobEffect(MobEffectCategory.HARMFUL, 0xC8C8C8) {}
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, id, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, id, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, LizardCore.MOD_ID);
    public static final Supplier<SoundEvent> PARRY_SOUND = SOUNDS.register("parry", SoundEvent::createVariableRangeEvent);

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LizardCore.MOD_ID);
    private static final Supplier<AttachmentType<Item>> RAISED = ATTACHMENTS.register("raised_weapon", () -> AttachmentType.builder(() -> Items.AIR).build());
    private static final Supplier<AttachmentType<Long>> EXPOSED_UNTIL = ATTACHMENTS.register("exposed_until", () -> AttachmentType.builder(() -> 0L).build());
    private static final Supplier<AttachmentType<Boolean>> DEFLECTED = ATTACHMENTS.register("deflected", () -> AttachmentType.builder(() -> false).build());

    private Parrying() {}

    public static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
        SOUNDS.register(modBus);
        ATTACHMENTS.register(modBus);
        if (!Features.on("parrying")) return;
        HandRules.blockOffhandWhen(player -> parryWeapon(player.getMainHandItem()));
        NeoForge.EVENT_BUS.addListener(Parrying::onRightClick);
        NeoForge.EVENT_BUS.addListener(Parrying::onUseStart);
        NeoForge.EVENT_BUS.addListener(Parrying::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(Parrying::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(Parrying::onProjectileImpact);
        NeoForge.EVENT_BUS.addListener(Parrying::onCrit);
        NeoForge.EVENT_BUS.addListener(Parrying::onAttack);
    }

    private static boolean stunned(LivingEntity e) {
        return e.hasEffect(STUNNED);
    }

    public static boolean parryWeapon(ItemStack stack) {
        return Features.on("parrying") && (stack.is(PARRY_MELEE) || stack.is(PARRY_MISSILE));
    }

    public static boolean blocking(LivingEntity entity) {
        return entity instanceof Player && entity.isUsingItem() && entity.getUsedItemHand() == InteractionHand.MAIN_HAND && parryWeapon(entity.getUseItem());
    }

    private static boolean perfect(Player player) {
        return BLOCK_DURATION - player.getUseItemRemainingTicks() <= FeatureConfig.PARRY_PERFECT.get();
    }

    private static void onRightClick(PlayerInteractEvent.RightClickItem e) {
        Player player = e.getEntity();
        ItemStack stack = e.getItemStack();
        if (e.getHand() != InteractionHand.MAIN_HAND || !parryWeapon(stack) || player.isUsingItem()) return;
        if (player.hasData(RAISED)) lower(player);
        if (player.getCooldowns().isOnCooldown(stack.getItem()) || stunned(player)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.CONSUME);
        player.startUsingItem(InteractionHand.MAIN_HAND);
        if (blocking(player)) player.setData(RAISED, stack.getItem());
    }

    private static void onUseStart(LivingEntityUseItemEvent.Start e) {
        if (e.getEntity() instanceof Player && e.getHand() == InteractionHand.MAIN_HAND && parryWeapon(e.getItem())) e.setDuration(BLOCK_DURATION);
    }

    private static void onPlayerTick(PlayerTickEvent.Post e) {
        if (e.getEntity().hasData(RAISED) && !blocking(e.getEntity())) lower(e.getEntity());
    }

    private static void lower(Player player) {
        Item weapon = player.removeData(RAISED);
        if (weapon != null) player.getCooldowns().addCooldown(weapon, FeatureConfig.PARRY_RECOVERY.get());
    }

    private static void land(Player player) {
        player.stopUsingItem();
        lower(player);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), PARRY_SOUND.get(), SoundSource.PLAYERS, 1.0F, PARRY_PITCH);
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent e) {
        DamageSource source = e.getSource();
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || source.getEntity() != attacker) return;
        if (stunned(attacker)) {
            e.setCanceled(true);
            return;
        }
        if (!(e.getEntity() instanceof Player player) || player.level().isClientSide || !blocking(player)) return;
        if (source.is(DamageTypeTags.IS_EXPLOSION) || !player.getUseItem().is(PARRY_MELEE)) return;
        e.setCanceled(true);
        boolean perfect = perfect(player);
        land(player);
        int stun = FeatureConfig.PARRY_STUN.get();
        attacker.addEffect(new MobEffectInstance(STUNNED, stun, 0, false, false, true), player);
        if (attacker instanceof Mob mob) mob.getNavigation().stop();
        if (perfect) attacker.setData(EXPOSED_UNTIL, attacker.level().getGameTime() + stun + FeatureConfig.PARRY_EXPOSED_GRACE.get());
    }

    private static void onProjectileImpact(ProjectileImpactEvent e) {
        if (!(e.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof Player player) || player.level().isClientSide) return;
        Projectile projectile = e.getProjectile();
        if (projectile.hasData(DEFLECTED) && projectile.getOwner() == player) {
            e.setCanceled(true);
            return;
        }
        if (!blocking(player) || !player.getUseItem().is(PARRY_MISSILE)) return;
        e.setCanceled(true);
        boolean perfect = perfect(player);
        land(player);
        if (perfect) {
            ItemHandlerHelper.giveItemToPlayer(player, itemOf(projectile));
            projectile.discard();
            return;
        }
        projectile.setData(DEFLECTED, true);
        projectile.deflect(DEFLECT_BEHIND, player, player, true);
    }

    private static final ProjectileDeflection DEFLECT_BEHIND = (projectile, entity, random) -> {
        double angle = Math.toRadians(FeatureConfig.PARRY_DEFLECT_ANGLE.get()) * (random.nextBoolean() ? 1 : -1);
        Vec3 back = entity.getLookAngle().scale(-1).yRot((float) angle).normalize();
        projectile.setDeltaMovement(back.scale(Math.max(0.6, projectile.getDeltaMovement().length() * 0.6)));
        projectile.hasImpulse = true;
    };

    private static ItemStack itemOf(Projectile projectile) {
        if (projectile instanceof AbstractArrow arrow) {
            if (arrow.getOwner() instanceof Player && arrow.pickup != AbstractArrow.Pickup.ALLOWED) return ItemStack.EMPTY;
            return arrow.getPickupItemStackOrigin().copyWithCount(1);
        }
        if (projectile instanceof AbstractHurtingProjectile || projectile instanceof WebShot || !(projectile instanceof ItemSupplier supplier)) return ItemStack.EMPTY;
        return supplier.getItem().copyWithCount(1);
    }

    private static void onCrit(CriticalHitEvent e) {
        ItemStack held = e.getEntity().getMainHandItem();
        float bonus = 1.0F;
        if (e.isVanillaCritical() && held.is(CAN_JUMP_CRIT)) bonus += FeatureConfig.JUMP_CRIT_BONUS.get().floatValue();
        Entity target = e.getTarget();
        if (held.is(CAN_PARRY_CRIT) && target.hasData(EXPOSED_UNTIL) && target.level().getGameTime() <= target.getData(EXPOSED_UNTIL)) {
            bonus += FeatureConfig.PARRY_CRIT_BONUS.get().floatValue();
            target.removeData(EXPOSED_UNTIL);
        }
        if (!e.isVanillaCritical() && bonus == 1.0F) return;
        e.setCriticalHit(bonus > 1.0F);
        e.setDamageMultiplier(bonus);
    }

    private static void onAttack(AttackEntityEvent e) {
        if (stunned(e.getEntity())) e.setCanceled(true);
    }
}
