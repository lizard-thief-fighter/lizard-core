package lizard_core.mixin.mining;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import lizard_core.mining.Mining;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.drill.DrillMovementBehaviour", remap = false)
public abstract class ContraptionDrillTierMixin {
    @ModifyReturnValue(method = "canBreak", at = @At("RETURN"))
    private boolean lizard_core$ironTier(boolean original, Level level, BlockPos pos, BlockState state) {
        return original && !Mining.deniedForIron(level, pos, state);
    }
}
