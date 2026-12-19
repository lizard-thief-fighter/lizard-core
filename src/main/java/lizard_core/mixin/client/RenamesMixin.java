package lizard_core.mixin.client;

import java.util.Map;
import lizard_core.client.Renames;
import net.minecraft.client.resources.language.ClientLanguage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ClientLanguage.class)
public abstract class RenamesMixin {
    @ModifyArg(method = "loadFrom", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableMap;copyOf(Ljava/util/Map;)Lcom/google/common/collect/ImmutableMap;", ordinal = 0))
    private static Map<String, String> lizard_core$renames(Map<String, String> map) {
        return Renames.apply(map);
    }
}
