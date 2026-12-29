package lizard_core.mixin.tweaks;

import lizard_core.tweaks.Fluids;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlowingFluid.class)
public abstract class PlacedFluidMixin {
    @Shadow
    private boolean canHoldFluid(BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        throw new AssertionError();
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void lizard_core$fall(Level level, BlockPos pos, FluidState state, CallbackInfo ci) {
        if (level instanceof ServerLevel server && Fluids.fall(server, pos, state, below -> canHoldFluid(level, pos.below(), below, state.getType()))) ci.cancel();
    }
}
