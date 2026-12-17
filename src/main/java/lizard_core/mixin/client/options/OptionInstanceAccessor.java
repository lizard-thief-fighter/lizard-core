package lizard_core.mixin.client.options;

import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(OptionInstance.class)
public interface OptionInstanceAccessor<T> {

    @Accessor("caption")
    Component lizard_core$caption();

    @Accessor("tooltip")
    OptionInstance.TooltipSupplier<T> lizard_core$tooltip();

    @Accessor("initialValue")
    T lizard_core$initialValue();
}
