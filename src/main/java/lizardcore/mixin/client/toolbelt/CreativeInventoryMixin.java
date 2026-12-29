package lizardcore.mixin.client.toolbelt;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import lizardcore.tweaks.Toolbelt;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeInventoryMixin {
    @ModifyExpressionValue(method = "selectTab", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/NonNullList;size()I"))
    private int lizardcore$noToolbeltSlots(int slots) {
        return Math.min(slots, Toolbelt.FIRST_EXTRA);
    }
}
