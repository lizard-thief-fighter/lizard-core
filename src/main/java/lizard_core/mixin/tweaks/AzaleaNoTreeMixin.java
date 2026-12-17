package lizard_core.mixin.tweaks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.AzaleaBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AzaleaBlock.class)
public class AzaleaNoTreeMixin {

    @ModifyReturnValue(method = "isValidBonemealTarget", at = @At("RETURN"))
    private boolean lizard_core$noAzaleaTrees(boolean original) {
        return false;
    }
}
