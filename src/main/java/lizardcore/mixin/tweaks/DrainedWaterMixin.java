package lizardcore.mixin.tweaks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import lizardcore.tweaks.DrainedWater;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlowingFluid.class)
public abstract class DrainedWaterMixin {
    @ModifyExpressionValue(method = "getNewLiquid", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/event/EventHooks;canCreateFluidSource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean lizardcore$stayDrained(boolean original, Level level, BlockPos pos, BlockState state) {
        return original && !DrainedWater.contains(level, pos);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void lizardcore$refilled(Level level, BlockPos pos, FluidState state, CallbackInfo ci) {
        if (state.isSource()) DrainedWater.forget(level, pos);
    }
}
