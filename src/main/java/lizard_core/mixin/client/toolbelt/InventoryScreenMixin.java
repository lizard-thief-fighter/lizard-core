package lizard_core.mixin.client.toolbelt;

import lizard_core.tweaks.Toolbelt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractContainerScreen<InventoryMenu> {
    private static final ResourceLocation lizard_core$TEXTURE = ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");

    private InventoryScreenMixin(InventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private boolean lizard_core$worn() {
        return minecraft != null && Toolbelt.worn(minecraft.player);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void lizard_core$layout(CallbackInfo ci) {
        boolean worn = lizard_core$worn();
        Toolbelt.layout(menu, worn);
        if (!worn) return;
        for (var child : children()) {
            if (child instanceof ImageButton button && button.getX() == leftPos + 104) {
                button.visible = false;
                button.active = false;
            }
        }
    }

    @Inject(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;renderEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphics;IIIIIFFFLnet/minecraft/world/entity/LivingEntity;)V"))
    private void lizard_core$grid(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        if (!lizard_core$worn()) return;
        int x = leftPos, y = topPos;
        graphics.fill(x + 96, y + 5, x + 172, y + 81, 0xFFC6C6C6);
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 3; col++)
                graphics.blit(lizard_core$TEXTURE, x + 105 + col * 18, y + 6 + row * 18, 7, 141, 18, 18);
        graphics.blit(lizard_core$TEXTURE, x + 123, y + 62, 153, 27, 18, 18);
        graphics.blit(lizard_core$TEXTURE, x + 105, y + 65, 135, 29, 16, 13);
    }

    @Inject(method = "renderLabels", at = @At("HEAD"), cancellable = true)
    private void lizard_core$noTitle(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (lizard_core$worn()) ci.cancel();
    }
}
