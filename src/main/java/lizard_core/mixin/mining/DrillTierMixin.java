package lizard_core.mixin.mining;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import lizard_core.mining.Mining;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.base.BlockBreakingKineticBlockEntity", remap = false)
public abstract class DrillTierMixin {
    @Shadow
    protected BlockPos breakingPos;

    @ModifyReturnValue(method = "canBreak", at = @At("RETURN"))
    private boolean lizard_core$ironTier(boolean original, BlockState state, float hardness) {
        if (!original || !((Object) this instanceof BlockEntity self) || !self.getBlockState().is(Mining.IRON_TIER_DRILLS)) return original;
        return !Mining.deniedForIron(self.getLevel(), breakingPos, state);
    }
}
