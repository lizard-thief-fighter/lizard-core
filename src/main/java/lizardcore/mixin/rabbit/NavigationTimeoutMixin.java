package lizardcore.mixin.rabbit;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PathNavigation.class)
public abstract class NavigationTimeoutMixin {
    @Unique
    private static final double LIZARDCORE$DEFAULT_TIMEOUT = 200.0;
    @Unique
    private static final double LIZARDCORE$MAX_TIMEOUT = 4000.0;

    @Shadow
    protected double timeoutLimit;

    @WrapOperation(method = "doStuckDetection", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;timeoutLimit:D", opcode = Opcodes.PUTFIELD))
    private void lizardcore$limitTimeout(PathNavigation navigation, double limit, Operation<Void> original) {
        original.call(navigation, limit > 0.0 ? Math.min(limit, LIZARDCORE$MAX_TIMEOUT) : LIZARDCORE$DEFAULT_TIMEOUT);
    }

    @Inject(method = "resetStuckTimeout", at = @At("TAIL"))
    private void lizardcore$defaultTimeout(CallbackInfo ci) {
        timeoutLimit = LIZARDCORE$DEFAULT_TIMEOUT;
    }
}
