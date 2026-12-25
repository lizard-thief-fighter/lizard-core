package lizard_core.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingScreen.class)
public abstract class SmithingScreenMixin {
    @Redirect(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/CyclingSlotBackground;render(Lnet/minecraft/world/inventory/AbstractContainerMenu;Lnet/minecraft/client/gui/GuiGraphics;FII)V", ordinal = 0))
    private void lizard_core$noTemplateIcon(CyclingSlotBackground icon, AbstractContainerMenu menu, GuiGraphics graphics, float partialTick, int x, int y) {
    }

    @Inject(method = "renderOnboardingTooltips", at = @At("HEAD"), cancellable = true)
    private void lizard_core$noTooltips(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        ci.cancel();
    }
}
