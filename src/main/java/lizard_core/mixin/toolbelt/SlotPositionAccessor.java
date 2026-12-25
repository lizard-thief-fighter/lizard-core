package lizard_core.mixin.toolbelt;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Slot.class)
public interface SlotPositionAccessor {
    @Mutable
    @Accessor("x")
    void lizard_core$setX(int x);

    @Mutable
    @Accessor("y")
    void lizard_core$setY(int y);
}
