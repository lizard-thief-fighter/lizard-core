package espresso_core;

import espresso_core.modifier.ModifierCommand;
import espresso_core.modifier.WorldModifiers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(EspressoCore.MOD_ID)
public final class EspressoCore {
    public static final String MOD_ID = "espresso_core";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredItem<Item> TOOL_HANDLE = ITEMS.registerSimpleItem("tool_handle");

    public EspressoCore(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(EspressoCore::addToCreativeTabs);
        NeoForge.EVENT_BUS.addListener((ServerStartingEvent e) -> WorldModifiers.get(e.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> WorldModifiers.clearPending());
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> ModifierCommand.register(e.getDispatcher()));
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(TOOL_HANDLE);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
