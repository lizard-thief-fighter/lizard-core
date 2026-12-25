package lizard_core.mixin.mining;

import java.util.List;
import lizard_core.tweaks.EarlyGame;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Tool.class)
public abstract class FlintTierOresMixin {
    @Shadow
    @Final
    private List<Tool.Rule> rules;

    @Inject(method = "isCorrectForDrops", at = @At("RETURN"), cancellable = true)
    private void lizard_core$flintTier(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !state.is(EarlyGame.FLINT_TIER_ORES)) return;
        for (Tool.Rule rule : rules) {
            if (rule.correctForDrops().orElse(false) && state.is(rule.blocks())) {
                cir.setReturnValue(true);
                return;
            }
        }
    }
}
