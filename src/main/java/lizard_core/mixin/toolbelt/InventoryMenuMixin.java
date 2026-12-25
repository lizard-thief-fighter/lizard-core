package lizard_core.mixin.toolbelt;

import lizard_core.tweaks.Toolbelt;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin {
    @Shadow
    @Final
    private CraftingContainer craftSlots;

    @Shadow
    @Final
    private Player owner;

    @ModifyArgs(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/TransientCraftingContainer;<init>(Lnet/minecraft/world/inventory/AbstractContainerMenu;II)V"))
    private void lizard_core$threeByThree(Args args) {
        args.set(1, 3);
        args.set(2, 3);
    }

    @ModifyArgs(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;<init>(Lnet/minecraft/world/Container;III)V"))
    private void lizard_core$remapCraftSlots(Args args) {
        if (args.get(0) != craftSlots) return;
        int index = args.get(1);
        args.set(1, index % 2 + index / 2 * 3);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void lizard_core$extraSlots(Inventory inventory, boolean active, Player player, CallbackInfo ci) {
        for (int cell : Toolbelt.EXTRA_CELLS)
            ((MenuAddSlotInvoker) this).lizard_core$addSlot(new Toolbelt.GridSlot(craftSlots, cell, player));
        Toolbelt.layout((InventoryMenu) (Object) this, false);
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void lizard_core$extraQuickMove(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (index < Toolbelt.FIRST_EXTRA) return;
        Slot slot = ((InventoryMenu) (Object) this).getSlot(index);
        if (!slot.hasItem()) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (!((MenuAddSlotInvoker) this).lizard_core$moveItemStackTo(stack, 9, 45, false)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        cir.setReturnValue(copy);
    }

    @Inject(method = {"getGridWidth", "getGridHeight"}, at = @At("RETURN"), cancellable = true)
    private void lizard_core$gridSize(CallbackInfoReturnable<Integer> cir) {
        if (!Toolbelt.worn(owner)) cir.setReturnValue(2);
    }
}
