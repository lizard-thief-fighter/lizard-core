package lizardcore.mixin.tweaks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import lizardcore.tweaks.Sconces;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StructureTemplate.class)
public class StructureSconceMixin {
    @ModifyExpressionValue(method = "loadPalette", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NbtUtils;readBlockState(Lnet/minecraft/core/HolderGetter;Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState lizardcore$swapSconces(BlockState state) {
        return Sconces.swap(state);
    }
}
