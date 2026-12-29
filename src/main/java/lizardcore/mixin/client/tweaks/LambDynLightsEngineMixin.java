package lizardcore.mixin.client.tweaks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.util.Arrays;

@Pseudo
@Mixin(targets = "dev.lambdaurora.lambdynlights.engine.DynamicLightingEngine", remap = false)
public class LambDynLightsEngineMixin {
    @Unique
    private static Field lizardcore$entries;

    @Inject(method = "resetSize", at = @At("TAIL"), require = 0)
    private void lizardcore$dropStaleEntries(CallbackInfo ci) {
        try {
            if (lizardcore$entries == null) {
                lizardcore$entries = this.getClass().getDeclaredField("spatialLookupEntries");
                lizardcore$entries.setAccessible(true);
            }
            if (lizardcore$entries.get(this) instanceof Object[] arr) Arrays.fill(arr, null);
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
