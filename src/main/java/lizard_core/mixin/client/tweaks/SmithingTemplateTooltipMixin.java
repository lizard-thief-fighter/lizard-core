package lizard_core.mixin.client.tweaks;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(SmithingTemplateItem.class)
public class SmithingTemplateTooltipMixin {
    @Shadow
    @Final
    private static Component APPLIES_TO_TITLE;

    @Inject(method = "appendHoverText", at = @At("TAIL"))
    private void lizard_core$noAppliesTo(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag, CallbackInfo ci) {
        int i = tooltip.indexOf(APPLIES_TO_TITLE);
        if (i < 0) return;
        tooltip.remove(i);
        if (i < tooltip.size()) tooltip.remove(i);
    }
}
