package lizardcore.mixin.client;

import java.util.Map;
import lizardcore.client.Renames;
import net.minecraft.client.resources.language.ClientLanguage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ClientLanguage.class)
public abstract class RenamesMixin {
    @ModifyArg(method = "loadFrom", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableMap;copyOf(Ljava/util/Map;)Lcom/google/common/collect/ImmutableMap;", ordinal = 0))
    private static Map<String, String> lizardcore$renames(Map<String, String> map) {
        return Renames.apply(map);
    }
}
