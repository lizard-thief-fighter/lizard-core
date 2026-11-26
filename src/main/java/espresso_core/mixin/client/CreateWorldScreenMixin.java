package espresso_core.mixin.client;

import espresso_core.client.CreateWorldModifiers;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldScreenMixin {
    @Inject(method = "createNewWorld", at = @At("HEAD"))
    private void espresso_core$applyModifiers(CallbackInfo ci) {
        CreateWorldModifiers.apply(((CreateWorldScreen) (Object) this).getUiState());
    }
}
