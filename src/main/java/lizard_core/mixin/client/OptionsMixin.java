package lizard_core.mixin.client;

import lizard_core.client.DefaultOptions;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

@Mixin(Options.class)
public abstract class OptionsMixin {
    @Shadow
    @Final
    private File optionsFile;

    @Inject(method = "load", at = @At("HEAD"))
    private void lizard_core$defaults(CallbackInfo ci) {
        DefaultOptions.copyIfMissing(optionsFile.toPath());
    }
}
