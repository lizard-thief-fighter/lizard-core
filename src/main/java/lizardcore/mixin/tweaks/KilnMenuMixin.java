package lizardcore.mixin.tweaks;

import lizardcore.tweaks.EarlyGame;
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
    private void lizardcore$kilnRefuses(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof FurnaceMenu && EarlyGame.kilnRefuses(stack)) cir.setReturnValue(false);
    }
}
