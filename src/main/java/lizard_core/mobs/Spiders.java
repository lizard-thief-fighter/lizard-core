package lizard_core.mobs;

import java.util.function.Supplier;
import lizard_core.FeatureConfig;
import lizard_core.Features;
import lizard_core.LizardCore;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Spider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Spiders {
    public static final TagKey<EntityType<?>> SHOOTERS = TagKey.create(Registries.ENTITY_TYPE, LizardCore.id("spider_rework"));
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, LizardCore.MOD_ID);
    public static final Supplier<EntityType<WebShot>> WEB_SHOT = ENTITY_TYPES.register("web_shot",
            () -> EntityType.Builder.<WebShot>of(WebShot::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("web_shot"));

    public static void register(IEventBus modBus) {
        ENTITY_TYPES.register(modBus);
        if (Features.on("spider_rework")) NeoForge.EVENT_BUS.addListener(Spiders::onJoin);
    }

    private static void onJoin(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide && e.getEntity() instanceof Spider spider && spider.getType().is(SHOOTERS))
            spider.goalSelector.addGoal(2, new ShootWebGoal(spider));
    }

    static final class ShootWebGoal extends Goal {
        private final Spider spider;
        private int cooldown;

        ShootWebGoal(Spider spider) {
            this.spider = spider;
        }

        private boolean valid() {
            LivingEntity t = spider.getTarget();
            if (t == null || !t.isAlive() || spider.isVehicle()) return false;
            double d = spider.distanceToSqr(t), min = FeatureConfig.SPIDER_MIN_RANGE.get(), max = FeatureConfig.SPIDER_MAX_RANGE.get();
            return d > min * min && d <= max * max;
        }

        @Override
        public boolean canUse() {
            return valid();
        }

        @Override
        public boolean canContinueToUse() {
            return valid();
        }

        @Override
        public void start() {
            if (cooldown <= 0) cooldown = 20 + spider.getRandom().nextInt(20);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = spider.getTarget();
            if (t == null) return;
            if (--cooldown > 0 || !spider.getSensing().hasLineOfSight(t)) return;
            cooldown = FeatureConfig.SPIDER_INTERVAL.get();
            WebShot shot = new WebShot(spider.level(), spider);
            double dx = t.getX() - spider.getX(), dy = t.getY(0.5) - shot.getY(), dz = t.getZ() - spider.getZ();
            double speed = FeatureConfig.SPIDER_WEB_SPEED.get();
            double flight = Math.sqrt(dx * dx + dz * dz) / (speed * 0.95);
            shot.shoot(dx, dy + 0.5 * WebShot.GRAVITY * flight * flight, dz, (float) speed, 2.0f);
            spider.playSound(SoundEvents.LLAMA_SPIT, 1.0f, 0.6f + spider.getRandom().nextFloat() * 0.2f);
            spider.level().addFreshEntity(shot);
        }
    }

    private Spiders() {}
}
