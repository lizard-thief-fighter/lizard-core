package lizard_core.combat;

import java.util.function.Supplier;
import lizard_core.FeatureConfig;
import lizard_core.Features;
import lizard_core.LizardCore;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class Parrying {
    public static final TagKey<Item> PARRY_MELEE = TagKey.create(Registries.ITEM, LizardCore.id("parry_melee"));
    public static final TagKey<Item> PARRY_MISSILE = TagKey.create(Registries.ITEM, LizardCore.id("parry_missile"));
    public static final TagKey<Item> CAN_JUMP_CRIT = TagKey.create(Registries.ITEM, LizardCore.id("can_jump_crit"));

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, LizardCore.MOD_ID);
    public static final DeferredHolder<MobEffect, MobEffect> STUNNED = EFFECTS.register("stunned", () -> new MobEffect(MobEffectCategory.HARMFUL, 0xC8C8C8) {});

    private static final DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, LizardCore.MOD_ID);
    public static final Supplier<net.minecraft.sounds.SoundEvent> PARRY_SOUND = SOUNDS.register("parry", () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(LizardCore.id("parry")));

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LizardCore.MOD_ID);
    private static final Supplier<AttachmentType<Long>> PARRY_UNTIL = ATTACHMENTS.register("parry_until", () -> AttachmentType.builder(() -> 0L).build());
    private static final Supplier<AttachmentType<Long>> EXPOSED_UNTIL = ATTACHMENTS.register("exposed_until", () -> AttachmentType.builder(() -> 0L).build());

    private static final net.minecraft.resources.ResourceLocation STUN_SLOW = LizardCore.id("stunned");

    private Parrying() {}

    public static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
        SOUNDS.register(modBus);
        ATTACHMENTS.register(modBus);
        if (!Features.on("parrying")) return;
        NeoForge.EVENT_BUS.addListener(Parrying::onRightClick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Parrying::onOffhandItem);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Parrying::onOffhandBlock);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Parrying::onOffhandEntity);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Parrying::onOffhandEntitySpecific);
        NeoForge.EVENT_BUS.addListener(Parrying::onUseStart);
        NeoForge.EVENT_BUS.addListener(Parrying::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(Parrying::onProjectileImpact);
        NeoForge.EVENT_BUS.addListener(Parrying::onCrit);
        NeoForge.EVENT_BUS.addListener(Parrying::onAttack);
        NeoForge.EVENT_BUS.addListener(Parrying::onTick);
    }

    private static boolean stunned(LivingEntity e) {
        return e.hasEffect(STUNNED);
    }

    private static boolean parrying(Player p) {
        return p.hasData(PARRY_UNTIL) && p.level().getGameTime() <= p.getData(PARRY_UNTIL);
    }

    public static boolean parryWeapon(ItemStack stack) {
        return Features.on("parrying") && (stack.is(PARRY_MELEE) || stack.is(PARRY_MISSILE));
    }

    private static void onRightClick(PlayerInteractEvent.RightClickItem e) {
        Player player = e.getEntity();
        ItemStack stack = e.getItemStack();
        if (e.getHand() != InteractionHand.MAIN_HAND || !parryWeapon(stack)) return;
        if (player.getCooldowns().isOnCooldown(stack.getItem()) || stunned(player) || player.isUsingItem()) return;
        e.setCanceled(true);
        e.setCancellationResult(net.minecraft.world.InteractionResult.CONSUME);
        player.startUsingItem(InteractionHand.MAIN_HAND);
        if (player.level().isClientSide) return;
        player.setData(PARRY_UNTIL, player.level().getGameTime() + FeatureConfig.PARRY_WINDOW.get());
        player.getCooldowns().addCooldown(stack.getItem(), FeatureConfig.PARRY_COOLDOWN.get());
    }

    private static boolean offhandBlocked(PlayerInteractEvent e) {
        return e.getHand() == InteractionHand.OFF_HAND && parryWeapon(e.getEntity().getMainHandItem());
    }

    private static void onOffhandItem(PlayerInteractEvent.RightClickItem e) {
        if (!offhandBlocked(e)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
    }

    private static void onOffhandBlock(PlayerInteractEvent.RightClickBlock e) {
        if (!offhandBlocked(e)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
    }

    private static void onOffhandEntity(PlayerInteractEvent.EntityInteract e) {
        if (!offhandBlocked(e)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
    }

    private static void onOffhandEntitySpecific(PlayerInteractEvent.EntityInteractSpecific e) {
        if (!offhandBlocked(e)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
    }

    private static void onUseStart(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start e) {
        if (e.getEntity() instanceof Player && parryWeapon(e.getItem())) e.setDuration(FeatureConfig.PARRY_WINDOW.get());
    }

    private static void success(Player player) {
        player.setData(PARRY_UNTIL, 0L);
        player.getCooldowns().addCooldown(player.getMainHandItem().getItem(), FeatureConfig.PARRY_SUCCESS_COOLDOWN.get());
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), PARRY_SOUND.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent e) {
        DamageSource source = e.getSource();
        if (source.getEntity() instanceof LivingEntity attacker && stunned(attacker) && source.getDirectEntity() == attacker) {
            e.setCanceled(true);
            return;
        }
        if (!(e.getEntity() instanceof Player player) || !parrying(player)) return;
        if (source.is(DamageTypeTags.IS_EXPLOSION) || !(source.getDirectEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != source.getEntity()) return;
        if (!player.getMainHandItem().is(PARRY_MELEE)) return;
        e.setCanceled(true);
        success(player);
        int stun = FeatureConfig.PARRY_STUN.get();
        attacker.addEffect(new MobEffectInstance(STUNNED, stun, 0, false, false, true), player);
        attacker.setData(EXPOSED_UNTIL, attacker.level().getGameTime() + stun + FeatureConfig.PARRY_EXPOSED_GRACE.get());
        if (attacker instanceof Mob mob) {
            mob.getNavigation().stop();
            var speed = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
            if (speed != null && !speed.hasModifier(STUN_SLOW)) speed.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(STUN_SLOW, -1.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static void onProjectileImpact(ProjectileImpactEvent e) {
        if (!(e.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof Player player) || player.level().isClientSide) return;
        if (!parrying(player) || !player.getMainHandItem().is(PARRY_MISSILE)) return;
        Projectile projectile = e.getProjectile();
        e.setCanceled(true);
        success(player);
        Vec3 look = player.getLookAngle();
        double angle = Math.toRadians(FeatureConfig.PARRY_DEFLECT_ANGLE.get()) * (player.getRandom().nextBoolean() ? 1 : -1);
        Vec3 back = look.scale(-1).yRot((float) angle).normalize();
        double speed = Math.max(0.6, projectile.getDeltaMovement().length() * 0.6);
        projectile.setDeltaMovement(back.scale(speed));
        projectile.setOwner(player);
        projectile.hasImpulse = true;
    }

    private static void onCrit(CriticalHitEvent e) {
        ItemStack held = e.getEntity().getMainHandItem();
        boolean rules = held.is(PARRY_MELEE) || held.is(CAN_JUMP_CRIT);
        float bonus = 1.0F;
        if (e.isVanillaCritical() && (!rules || held.is(CAN_JUMP_CRIT))) bonus += FeatureConfig.JUMP_CRIT_BONUS.get().floatValue();
        Entity target = e.getTarget();
        if (target.hasData(EXPOSED_UNTIL) && target.level().getGameTime() <= target.getData(EXPOSED_UNTIL)) {
            bonus += FeatureConfig.PARRY_CRIT_BONUS.get().floatValue();
            target.setData(EXPOSED_UNTIL, 0L);
        }
        if (!rules && !e.isVanillaCritical() && bonus == 1.0F) return;
        e.setCriticalHit(bonus > 1.0F);
        e.setDamageMultiplier(bonus);
    }

    private static void onAttack(AttackEntityEvent e) {
        if (stunned(e.getEntity())) e.setCanceled(true);
    }

    private static void onTick(EntityTickEvent.Pre e) {
        if (!(e.getEntity() instanceof Mob mob) || mob.level().isClientSide) return;
        var speed = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (stunned(mob)) {
            mob.getNavigation().stop();
            mob.setJumping(false);
        } else if (speed != null && speed.hasModifier(STUN_SLOW)) {
            speed.removeModifier(STUN_SLOW);
        }
    }
}
