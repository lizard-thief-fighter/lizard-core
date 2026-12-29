package lizardcore.client.tweaks;

import lizardcore.Features;
import lizardcore.LizardCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.List;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class BedTips {
    private BedTips() {}

    private static boolean applies(Screen screen) {
        return screen instanceof InBedChatScreen && Features.on("sleep_tips");
    }

    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        if (!applies(event.getScreen())) return;
        for (var listener : List.copyOf(event.getListenersList())) {
            if (listener instanceof EditBox) event.removeListener(listener);
        }
        event.getScreen().setFocused(null);
    }

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Pre event) {
        Screen screen = event.getScreen();
        if (!applies(screen)) return;
        event.setCanceled(true);
        for (var child : screen.children()) {
            if (!(child instanceof Button leave)) continue;
            leave.render(event.getGuiGraphics(), event.getMouseX(), event.getMouseY(), event.getPartialTick());
            int beside = leave.getX() - 16;
            boolean fits = beside >= 160;
            Tips.render(event.getGuiGraphics(), Minecraft.getInstance().font, fits ? screen.height - 8 : leave.getY() - 8, fits ? beside : screen.width - 16);
            return;
        }
    }

    @SubscribeEvent
    public static void onType(ScreenEvent.CharacterTyped.Pre event) {
        if (applies(event.getScreen())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onKey(ScreenEvent.KeyPressed.Pre event) {
        if (!applies(event.getScreen())) return;
        Minecraft minecraft = Minecraft.getInstance();
        String initial = minecraft.options.keyChat.matches(event.getKeyCode(), event.getScanCode()) ? ""
                : minecraft.options.keyCommand.matches(event.getKeyCode(), event.getScanCode()) ? "/" : null;
        if (initial == null) return;
        minecraft.tell(() -> minecraft.setScreen(new ChatScreen(initial)));
        event.setCanceled(true);
    }
}
