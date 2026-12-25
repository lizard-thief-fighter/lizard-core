package lizard_core.mixin.toolbelt;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerMenu.class)
public interface MenuAddSlotInvoker {
    @Invoker("addSlot")
    Slot lizard_core$addSlot(Slot slot);

    @Invoker("moveItemStackTo")
    boolean lizard_core$moveItemStackTo(net.minecraft.world.item.ItemStack stack, int start, int end, boolean reverse);
}
