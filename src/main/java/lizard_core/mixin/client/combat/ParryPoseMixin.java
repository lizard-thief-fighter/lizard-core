package lizard_core.mixin.client.combat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import lizard_core.combat.Parrying;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ParryPoseMixin {
    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;applyItemArmTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V", shift = At.Shift.AFTER))
    private void lizard_core$swordBlock(AbstractClientPlayer player, float partialTicks, float pitch, InteractionHand hand, float swing, ItemStack stack,
                                         float equip, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (!player.isUsingItem() || player.getUsedItemHand() != hand || player.getUseItemRemainingTicks() <= 0) return;
        if (stack.getUseAnimation() != UseAnim.BLOCK || !Parrying.parryWeapon(stack)) return;
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        int k = arm == HumanoidArm.RIGHT ? 1 : -1;
        pose.translate(k * -0.14142136F, 0.08F, 0.14142136F);
        pose.mulPose(Axis.XP.rotationDegrees(-102.25F));
        pose.mulPose(Axis.YP.rotationDegrees(k * 13.365F));
        pose.mulPose(Axis.ZP.rotationDegrees(k * 78.05F));
    }
}
