package lizard_core.mixin.tweaks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import lizard_core.tweaks.Adzes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.common.ItemAbility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HoeItem.class)
public abstract class AdzeMixin {
    @WrapMethod(method = "useOn")
    private InteractionResult lizard_core$adze(UseOnContext context, Operation<InteractionResult> original) {
        InteractionResult till = original.call(context);
        return till.consumesAction() ? till : Adzes.scrape(context);
    }

    @ModifyReturnValue(method = "canPerformAction", at = @At("RETURN"))
    private boolean lizard_core$adzeAbilities(boolean original, ItemStack stack, ItemAbility ability) {
        return original || Adzes.gained(ability);
    }
}
