package lizard_core.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Optional;
import lizard_core.tweaks.EarlyGame;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class KilnBlockEntityMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"))
    private static Optional lizard_core$kilnRefuses(RecipeManager.CachedCheck check, RecipeInput input, Level level, Operation<Optional> original, @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace) {
        if (furnace instanceof FurnaceBlockEntity && EarlyGame.kilnRefuses(input.getItem(0))) return Optional.empty();
        return original.call(check, input, level);
    }

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void lizard_core$kilnRefusesInput(int index, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (index == 0 && (Object) this instanceof FurnaceBlockEntity && EarlyGame.kilnRefuses(stack)) cir.setReturnValue(false);
    }
}
