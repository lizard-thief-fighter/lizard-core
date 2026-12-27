package lizard_core.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.HoeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.block.dispenser.DispenserBehaviorsManager", remap = false)
public class DispenserAdzeRegisterMixin {
    @WrapOperation(method = "registerBehaviors", require = 0, at = @At(value = "CONSTANT", args = "classValue=net/minecraft/world/item/AxeItem"))
    private static boolean lizard_core$adzeInDispensers(Object item, Operation<Boolean> original) {
        return item instanceof HoeItem;
    }
}
