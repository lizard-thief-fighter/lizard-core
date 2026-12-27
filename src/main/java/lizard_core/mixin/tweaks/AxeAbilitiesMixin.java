package lizard_core.mixin.tweaks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import lizard_core.tweaks.Adzes;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AxeItem.class)
public abstract class AxeAbilitiesMixin {
    @ModifyReturnValue(method = "canPerformAction", at = @At("RETURN"))
    private boolean lizard_core$movedToAdze(boolean original, ItemStack stack, ItemAbility ability) {
        return original && !Adzes.MOVED.contains(ability);
    }
}
