package lizard_core.mixin.tweaks;

import lizard_core.tweaks.BrokenItems;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackBrokenMixin {
    @Unique
    private boolean lizard_core$isBroken() {
        return BrokenItems.isBroken((ItemStack) (Object) this);
    }

    @Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
    private void lizard_core$brokenNoMiningSpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        if (lizard_core$isBroken()) {
            cir.setReturnValue(1.0F);
            cir.cancel();
        }
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void lizard_core$brokenDontUse(Level level, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (lizard_core$isBroken()) {
            cir.setReturnValue(InteractionResultHolder.fail((ItemStack) (Object) this));
            cir.cancel();
        }
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void lizard_core$brokenDontUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (lizard_core$isBroken()) {
            cir.setReturnValue(InteractionResult.FAIL);
            cir.cancel();
        }
    }

    @Inject(method = "interactLivingEntity", at = @At("HEAD"), cancellable = true)
    private void lizard_core$brokenDontInteract(Player user, LivingEntity entity, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (lizard_core$isBroken()) {
            cir.setReturnValue(InteractionResult.FAIL);
            cir.cancel();
        }
    }

    @Inject(method = "isCorrectToolForDrops", at = @At("HEAD"), cancellable = true)
    private void lizard_core$brokenNotCorrectTool(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (lizard_core$isBroken()) {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }

    @Inject(method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V", at = @At("HEAD"), cancellable = true)
    private void lizard_core$brokenHasNoAttributes(EquipmentSlot slot, BiConsumer<Holder<Attribute>, AttributeModifier> consumer, CallbackInfo ci) {
        if (lizard_core$isBroken()) {
            ci.cancel();
        }
    }

    @ModifyExpressionValue(
            method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isDamageableItem()Z")
    )
    private boolean lizard_core$brokenNoDamage(boolean original) {
        return original && !lizard_core$isBroken();
    }

    @ModifyExpressionValue(
            method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getMaxDamage()I")
    )
    private int lizard_core$dontBreak(int original, int amount, ServerLevel level, @Nullable LivingEntity entity, Consumer<Item> onBreak) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getDamageValue() >= original) {
            onBreak.accept(self.getItem());
            return Integer.MAX_VALUE;
        }
        return original;
    }

    @Inject(method = "getTooltipLines", at = @At("RETURN"), cancellable = true)
    public void lizard_core$brokenShowTooltip(Item.TooltipContext tooltipContext, Player player, TooltipFlag tooltipFlag, CallbackInfoReturnable<List<Component>> cir) {
        if (lizard_core$isBroken()) {
            List<Component> list = new ArrayList<>(cir.getReturnValue());
            list.add(Component.translatable("item.lizard_core.broken").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
            cir.setReturnValue(list);
        }
    }
}
