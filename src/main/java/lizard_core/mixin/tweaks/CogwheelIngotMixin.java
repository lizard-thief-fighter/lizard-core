package lizard_core.mixin.tweaks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import lizard_core.tweaks.MetalCogwheels;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "com.kipti.bnb.content.decoration.cogwheel_material.CogwheelMaterialBehaviour")
public class CogwheelIngotMixin {
    @ModifyVariable(method = "applyMaterialIfValid", require = 0, at = @At("HEAD"), argsOnly = true)
    private ItemStack lizard_core$ingotAsBlock(ItemStack stack, @Share("metal") LocalBooleanRef metal) {
        ItemStack block = MetalCogwheels.blockFor(stack);
        if (block.isEmpty()) return stack;
        metal.set(true);
        return block;
    }

    @ModifyExpressionValue(method = "applyMaterialIfValid", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean lizard_core$allowMetal(boolean planks, @Share("metal") LocalBooleanRef metal) {
        return planks || metal.get();
    }
}
