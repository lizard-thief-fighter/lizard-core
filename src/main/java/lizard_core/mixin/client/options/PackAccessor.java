package lizard_core.mixin.client.options;

import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Pack.class)
public interface PackAccessor {

    @Accessor("metadata")
    Pack.Metadata lizard_core$metadata();
}
