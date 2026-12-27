package lizard_core.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import lizard_core.tweaks.Adzes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.block.dispenser.FakePlayerUseItemBehavior", remap = false)
public class DispenserAdzeUseMixin {
    @WrapOperation(method = "customBehavior", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult lizard_core$adzeOnlyScrapes(ItemStack stack, UseOnContext context, Operation<InteractionResult> original) {
        return stack.getItem() instanceof HoeItem ? Adzes.scrape(context) : original.call(stack, context);
    }
}
