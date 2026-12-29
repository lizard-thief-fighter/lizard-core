package lizard_core.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import lizard_core.FeatureConfig;
import lizard_core.Features;
import lizard_core.LizardCore;
import lizard_core.combat.Parrying;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class ParryClient {
    private static final float VANILLA_USE_SPEED = 0.2F;

    private static boolean wasBlocking;
    private static boolean needsRelease;

    private ParryClient() {}

    private static final IClientItemExtensions POSE = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return hand == InteractionHand.MAIN_HAND && Parrying.blocking(entity) ? HumanoidModel.ArmPose.BLOCK : null;
        }

        @Override
        public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equip, float swing) {
            if (arm != player.getMainArm() || !Parrying.blocking(player)) return false;
            int k = arm == HumanoidArm.RIGHT ? 1 : -1;
            pose.translate(k * 0.56F, -0.52F + equip * -0.6F, -0.72F);
            pose.translate(k * -0.14142136F, 0.08F, 0.14142136F);
            pose.mulPose(Axis.XP.rotationDegrees(-102.25F));
            pose.mulPose(Axis.YP.rotationDegrees(k * 13.365F));
            pose.mulPose(Axis.ZP.rotationDegrees(k * 78.05F));
            return true;
        }
    };

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onExtensions(RegisterClientExtensionsEvent e) {
        if (!Features.on("parrying")) return;
        e.registerItem(POSE, BuiltInRegistries.ITEM.stream().filter(item -> item instanceof TieredItem && !e.isItemRegistered(item)).toArray(Item[]::new));
    }

    @SubscribeEvent
    public static void onMovement(MovementInputUpdateEvent e) {
        if (e.getEntity().isPassenger() || !Parrying.blocking(e.getEntity())) return;
        float scale = FeatureConfig.PARRY_BLOCK_SPEED.get().floatValue() / VANILLA_USE_SPEED;
        e.getInput().leftImpulse *= scale;
        e.getInput().forwardImpulse *= scale;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre e) {
        Minecraft mc = Minecraft.getInstance();
        boolean blocking = mc.player != null && Parrying.blocking(mc.player);
        if (!mc.options.keyUse.isDown()) needsRelease = false;
        else if (wasBlocking && !blocking) needsRelease = true;
        wasBlocking = blocking;
    }

    @SubscribeEvent
    public static void onUseKey(InputEvent.InteractionKeyMappingTriggered e) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!e.isUseItem() || !needsRelease || player == null || !Parrying.parryWeapon(player.getMainHandItem())) return;
        e.setSwingHand(false);
        e.setCanceled(true);
    }
}
