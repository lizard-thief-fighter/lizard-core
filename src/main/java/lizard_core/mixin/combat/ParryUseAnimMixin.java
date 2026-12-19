package lizard_core.mixin.combat;

import lizard_core.combat.Parrying;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ParryUseAnimMixin {
    @Inject(method = "getUseAnimation", at = @At("HEAD"), cancellable = true)
    private void lizard_core$parryAnim(ItemStack stack, CallbackInfoReturnable<UseAnim> cir) {
        if (Parrying.parryWeapon(stack)) cir.setReturnValue(UseAnim.BLOCK);
    }
}
