package lizard_core.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import lizard_core.tweaks.BrokenItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity")
public class CuttingBoardBrokenToolMixin {
    @WrapOperation(method = "getMatchingRecipe", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/Ingredient;test(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean lizard_core$brokenToolCantCut(Ingredient ingredient, ItemStack tool, Operation<Boolean> original) {
        return !BrokenItems.isBroken(tool) && original.call(ingredient, tool);
    }
}
