package lizard_core.mixin.client.options;

import lizard_core.client.options.PackDefaults;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Options.class)
public class OptionsNameCaptureMixin {

    @ModifyArg(method = "processDumpedOptions", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options$OptionAccess;process(Ljava/lang/String;Lnet/minecraft/client/OptionInstance;)V"), index = 1)
    private OptionInstance<?> lizard_core$captureDumpedName(String name, OptionInstance<?> option) {
        PackDefaults.record(name, option);
        return option;
    }

    @ModifyArg(method = {"processOptions", "processOptionsForge"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options$FieldAccess;process(Ljava/lang/String;Lnet/minecraft/client/OptionInstance;)V"), index = 1)
    private OptionInstance<?> lizard_core$captureName(String name, OptionInstance<?> option) {
        PackDefaults.record(name, option);
        return option;
    }
}
