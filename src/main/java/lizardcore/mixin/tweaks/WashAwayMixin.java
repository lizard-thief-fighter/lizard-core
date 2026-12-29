package lizardcore.mixin.tweaks;

import lizardcore.LizardCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FlowingFluid.class)
public abstract class WashAwayMixin {
    @Unique
    private static final TagKey<Block> lizardcore$WASHES_AWAY = TagKey.create(Registries.BLOCK, LizardCore.id("washes_away"));

    @Shadow
    protected abstract void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state);

    @Unique
    private static boolean lizardcore$washesAway(BlockState state, Fluid fluid) {
        return fluid == Fluids.FLOWING_WATER && state.is(lizardcore$WASHES_AWAY) && state.getFluidState().isEmpty();
    }

    @Inject(method = "canHoldFluid", at = @At("HEAD"), cancellable = true)
    private void lizardcore$flowInto(BlockGetter level, BlockPos pos, BlockState state, Fluid fluid, CallbackInfoReturnable<Boolean> cir) {
        if (lizardcore$washesAway(state, fluid)) cir.setReturnValue(true);
    }

    @Inject(method = "spreadTo", at = @At("HEAD"), cancellable = true)
    private void lizardcore$washAway(LevelAccessor level, BlockPos pos, BlockState state, Direction direction, FluidState fluid, CallbackInfo ci) {
        if (!lizardcore$washesAway(state, fluid.getType())) return;
        beforeDestroyingBlock(level, pos, state);
        level.setBlock(pos, fluid.createLegacyBlock(), 3);
        ci.cancel();
    }
}
