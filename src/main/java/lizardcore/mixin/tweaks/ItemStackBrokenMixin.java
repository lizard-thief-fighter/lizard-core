package lizardcore.mixin.tweaks;

import lizardcore.tweaks.BrokenItems;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackBrokenMixin {
    @Unique
    private boolean lizardcore$isBroken() {
        return BrokenItems.isBroken((ItemStack) (Object) this);
    }

    public boolean canPerformAction(ItemAbility ability) {
        ItemStack self = (ItemStack) (Object) this;
        return !lizardcore$isBroken() && self.getItem().canPerformAction(self, ability);
    }

    @Inject(method = "interactLivingEntity", at = @At("HEAD"), cancellable = true)
    private void lizardcore$brokenDontInteract(Player user, LivingEntity entity, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (lizardcore$isBroken()) {
            cir.setReturnValue(InteractionResult.FAIL);
            cir.cancel();
        }
    }

    @ModifyExpressionValue(
            method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isDamageableItem()Z")
    )
    private boolean lizardcore$brokenNoDamage(boolean original) {
        return original && !lizardcore$isBroken();
    }

    @ModifyExpressionValue(
            method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getMaxDamage()I")
    )
    private int lizardcore$dontBreak(int original, int amount, ServerLevel level, @Nullable LivingEntity entity, Consumer<Item> onBreak) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getDamageValue() >= original) {
            onBreak.accept(self.getItem());
            return Integer.MAX_VALUE;
        }
        return original;
    }

}
