package lizard_core.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import lizard_core.LizardCore;
import lizard_core.tweaks.EarlyGame;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class FirestarterClient {
    private FirestarterClient() {}

    @SubscribeEvent
    public static void onExtensions(RegisterClientExtensionsEvent e) {
        e.registerItem(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
                HumanoidArm using = player.getUsedItemHand() == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
                if (!player.isUsingItem() || player.getUseItemRemainingTicks() <= 0 || using != arm || !player.getUseItem().is(EarlyGame.FIRESTARTER.get())) return false;
                float ticks = player.getUseItemRemainingTicks() - partialTick + 1.0F;
                float progress = ticks / EarlyGame.Firestarter.DURATION;
                if (progress < 0.8F) pose.translate(0.0F, Mth.abs(Mth.cos(ticks / 4.0F * (float) Math.PI) * 0.1F), 0.0F);
                float lift = 1.0F - (float) Math.pow(progress, 27.0);
                int side = arm == HumanoidArm.RIGHT ? 1 : -1;
                pose.translate(lift * 0.6F * side, lift * -0.5F, 0.0F);
                pose.mulPose(Axis.YP.rotationDegrees(side * lift * 90.0F));
                pose.mulPose(Axis.XP.rotationDegrees(lift * 10.0F));
                pose.mulPose(Axis.ZP.rotationDegrees(side * lift * 30.0F));
                pose.translate(side * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);
                return true;
            }
        }, EarlyGame.FIRESTARTER.get());
    }
}
