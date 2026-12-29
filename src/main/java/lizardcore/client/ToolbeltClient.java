package lizardcore.client;

import lizardcore.Features;
import lizardcore.LizardCore;
import lizardcore.tweaks.Toolbelt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class ToolbeltClient {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");
    private static final int OFFSCREEN = -10000;

    private ToolbeltClient() {}

    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        if (!Features.on("toolbelt") || !(event.getScreen() instanceof InventoryScreen screen)) return;
        boolean worn = Toolbelt.worn(Minecraft.getInstance().player);
        Toolbelt.layout(screen.getMenu(), worn);
        if (!worn) return;
        screen.titleLabelX = OFFSCREEN;
        for (var listener : event.getListenersList()) {
            if (listener instanceof ImageButton button && button.getX() == screen.getGuiLeft() + 104) {
                button.visible = false;
                button.active = false;
            }
        }
    }

    @SubscribeEvent
    public static void onBackground(ContainerScreenEvent.Render.Background event) {
        if (!(event.getContainerScreen() instanceof InventoryScreen screen) || !Toolbelt.worn(Minecraft.getInstance().player)) return;
        GuiGraphics graphics = event.getGuiGraphics();
        int x = screen.getGuiLeft(), y = screen.getGuiTop();
        graphics.fill(x + 96, y + 5, x + 172, y + 81, 0xFFC6C6C6);
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 3; col++)
                graphics.blit(TEXTURE, x + 105 + col * 18, y + 6 + row * 18, 7, 141, 18, 18);
        graphics.blit(TEXTURE, x + 123, y + 62, 153, 27, 18, 18);
        graphics.blit(TEXTURE, x + 105, y + 65, 135, 29, 16, 13);
    }
}
