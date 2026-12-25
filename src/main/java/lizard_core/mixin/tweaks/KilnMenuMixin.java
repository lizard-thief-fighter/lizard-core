package lizard_core.mixin.tweaks;

import lizard_core.tweaks.EarlyGame;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceMenu.class)
public abstract class KilnMenuMixin {
    @Inject(method = "canSmelt", at = @At("HEAD"), cancellable = true)
    private void lizard_core$kilnRefuses(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof FurnaceMenu && EarlyGame.kilnRefuses(stack)) cir.setReturnValue(false);
    }
}
