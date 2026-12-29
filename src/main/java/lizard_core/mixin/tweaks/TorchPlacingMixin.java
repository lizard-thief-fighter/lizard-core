package lizard_core.mixin.tweaks;

import lizard_core.tweaks.HandRules;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class TorchPlacingMixin {
    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void lizard_core$noTorches(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context.getItemInHand().is(HandRules.UNPLACEABLE_TORCHES)) cir.setReturnValue(InteractionResult.PASS);
    }
}
