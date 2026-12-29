package lizardcore.client;

import lizardcore.Features;
import lizardcore.LizardCore;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.List;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class RecipeBookButton {
    private RecipeBookButton() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onInit(ScreenEvent.Init.Post event) {
        if (!Features.on("no_recipe_book")) return;
        for (GuiEventListener listener : List.copyOf(event.getListenersList())) {
            if (listener instanceof ImageButton button && isBook(button)) event.removeListener(button);
        }
    }

    private static boolean isBook(ImageButton button) {
        WidgetSprites sprites = button.sprites;
        return sprites != null && sprites.enabled().getPath().equals("recipe_book/button");
    }
}
