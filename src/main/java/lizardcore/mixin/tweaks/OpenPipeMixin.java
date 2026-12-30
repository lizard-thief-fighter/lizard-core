package lizardcore.mixin.tweaks;

import lizardcore.tweaks.DrainedWater;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.fluids.OpenEndedPipe", remap = false)
public abstract class OpenPipeMixin {
    @Shadow
    private Level world;

    @Shadow
    private BlockPos outputPos;

    @Inject(method = "removeFluidFromSpace", at = @At("HEAD"))
    private void lizardcore$drain(boolean simulate, CallbackInfoReturnable<?> cir) {
        if (world != null) DrainedWater.mark(world, outputPos);
    }
}
