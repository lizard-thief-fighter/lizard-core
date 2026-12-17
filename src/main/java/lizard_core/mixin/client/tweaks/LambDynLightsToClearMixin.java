package lizard_core.mixin.client.tweaks;

import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.util.List;

@Pseudo
@Mixin(targets = "dev.lambdaurora.lambdynlights.LambDynLights", remap = false)
public class LambDynLightsToClearMixin {
    @Inject(method = "onChangeWorld", at = @At("TAIL"), require = 0)
    private void lizard_core$dropStaleSources(ClientLevel level, CallbackInfo ci) {
        if (level != null) return;
        try {
            Field f = this.getClass().getDeclaredField("toClear");
            f.setAccessible(true);
            if (f.get(this) instanceof List<?> list) list.clear();
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
