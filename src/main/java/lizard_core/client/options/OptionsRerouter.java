package lizard_core.client.options;

import lizard_core.Features;
import lizard_core.LizardCore;
import lizard_core.mixin.client.options.OptionsScreenAccessor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class OptionsRerouter {
    private OptionsRerouter() {}

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (!Features.on("settings_screen")) return;
        Screen screen = event.getScreen();
        if (screen != null && screen.getClass() == OptionsScreen.class) {
            event.setNewScreen(new SettingsScreen(((OptionsScreenAccessor) screen).lizard_core$lastScreen()));
        }
    }
}
