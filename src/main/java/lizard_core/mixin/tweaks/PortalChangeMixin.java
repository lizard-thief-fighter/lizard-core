package lizard_core.mixin.tweaks;

import lizard_core.tweaks.PortalCompass;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class PortalChangeMixin {
    @Inject(method = "onBlockStateChange", at = @At("HEAD"))
    private void lizard_core$trackPortals(BlockPos pos, BlockState before, BlockState after, CallbackInfo ci) {
        PortalCompass.onBlockChange((ServerLevel) (Object) this, pos, before, after);
    }
}
