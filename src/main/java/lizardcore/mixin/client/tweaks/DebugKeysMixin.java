package lizardcore.mixin.client.tweaks;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyboardHandler.class)
public class DebugKeysMixin {
    @Shadow
    private long debugCrashKeyTime;

    @Inject(method = "handleDebugKeys", at = @At("HEAD"), cancellable = true)
    private void lizardcore$onlyUsefulKeys(int key, CallbackInfoReturnable<Boolean> cir) {
        if (key != InputConstants.KEY_T && key != InputConstants.KEY_H && key != InputConstants.KEY_F4) cir.setReturnValue(false);
    }

    @ModifyArg(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;pauseGame(Z)V"))
    private boolean lizardcore$normalPause(boolean pauseOnly) {
        return false;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void lizardcore$noCrashKey(CallbackInfo ci) {
        debugCrashKeyTime = -1L;
    }
}
