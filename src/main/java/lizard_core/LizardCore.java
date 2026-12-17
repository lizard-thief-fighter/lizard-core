package lizard_core;

import lizard_core.food.FoodGroups;
import lizard_core.perf.Leaks;
import lizard_core.quill.Quills;
import lizard_core.modifier.ModifierCommand;
import lizard_core.modifier.VillageRules;
import lizard_core.modifier.WorldModifiers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(LizardCore.MOD_ID)
public final class LizardCore {
    public static final String MOD_ID = "lizard_core";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredItem<Item> TOOL_HANDLE = ITEMS.registerSimpleItem("tool_handle");
    public static final DeferredItem<Item> BREAD_SLICE = ITEMS.registerSimpleItem("bread_slice");

    public LizardCore(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(LizardCore::addToCreativeTabs);
        modBus.addListener(BuiltInPacks::register);
        if (Features.on("food_groups")) FoodGroups.register(modBus);
        if (Features.on("quills")) Quills.register(modBus);
        if (Features.on("leak_fixes")) Leaks.register();
        if (Features.on("world_modifiers")) {
            NeoForge.EVENT_BUS.addListener((LevelEvent.Load e) -> {
                if (e.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD) WorldModifiers.get(level);
            });
            NeoForge.EVENT_BUS.addListener((ServerStartingEvent e) -> e.getServer().setDifficulty(WorldModifiers.get(e.getServer()).difficulty().vanilla, true));
            NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> WorldModifiers.unload());
            NeoForge.EVENT_BUS.addListener(VillageRules::onEntityJoin);
            NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> ModifierCommand.register(e.getDispatcher()));
        }
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(TOOL_HANDLE);
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(BREAD_SLICE);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
