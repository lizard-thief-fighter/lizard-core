package lizardcore.mixin.client.tweaks;

import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenOverlay.class)
public class DebugScreenMixin {
    @Inject(method = "toggleOverlay", at = @At("HEAD"), cancellable = true)
    private void lizardcore$staysOff(CallbackInfo ci) {
        ci.cancel();
    }
}
