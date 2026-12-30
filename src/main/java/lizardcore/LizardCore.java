package lizardcore;

import lizardcore.data.FeatureCondition;
import lizardcore.food.FoodGroups;
import lizardcore.loot.FreshCopperModifier;
import lizardcore.loot.RemoveDropsModifier;
import lizardcore.mobs.MobTweaks;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import lizardcore.perf.Leaks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(LizardCore.MOD_ID)
public final class LizardCore {
    public static final String MOD_ID = "lizardcore";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredItem<Item> TOOL_HANDLE = ITEMS.registerSimpleItem("tool_handle");
    public static final DeferredItem<Item> CINNABAR = ITEMS.registerSimpleItem("cinnabar");
    public static final DeferredItem<Item> BREAD_SLICE = ITEMS.registerSimpleItem("bread_slice");

    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, MOD_ID);
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MOD_ID);

    static {
        CONDITIONS.register("feature", () -> FeatureCondition.CODEC);
        LOOT_MODIFIERS.register("remove_drops", () -> RemoveDropsModifier.CODEC);
        LOOT_MODIFIERS.register("fresh_copper", () -> FreshCopperModifier.CODEC);
    }

    public LizardCore(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.STARTUP, FeatureConfig.SPEC, Features.FILE);
        ConfigDefaults.write();
        ITEMS.register(modBus);
        CONDITIONS.register(modBus);
        LOOT_MODIFIERS.register(modBus);
        MobTweaks.register(modBus);
        lizardcore.mining.Mining.register(modBus);
        lizardcore.mobs.Spiders.register(modBus);
        lizardcore.mobs.Weapons.register(modBus);
        lizardcore.combat.Parrying.register(modBus);
        lizardcore.combat.Hitboxes.register(modBus);
        lizardcore.combat.EnemyProjectiles.register();
        lizardcore.prospect.Prospecting.register(modBus);
        lizardcore.tweaks.TweakEvents.register();
        lizardcore.tweaks.Toolbelt.register(modBus);
        lizardcore.tweaks.HandRules.register();
        lizardcore.tweaks.FallDamage.register();
        lizardcore.tweaks.EarlyGame.register(modBus);
        lizardcore.tweaks.Rubber.register();
        lizardcore.tweaks.Recycling.register();
        lizardcore.tweaks.CopperKnife.register();
        lizardcore.tweaks.Adzes.register(modBus);
        lizardcore.tweaks.PortalCompass.register(modBus);
        lizardcore.tweaks.Workstations.register(modBus);
        lizardcore.blocks.Terracotta.register(modBus);
        modBus.addListener(LizardCore::addToCreativeTabs);
        if (Features.on("food_groups")) FoodGroups.register(modBus);
        if (Features.on("leak_fixes")) Leaks.register();
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(lizardcore.tweaks.EarlyGame.MUD_COB);
            event.accept(lizardcore.tweaks.EarlyGame.MUD_BRICK);
            event.accept(TOOL_HANDLE);
            event.accept(lizardcore.tweaks.Rubber.RUBBER);
            event.accept(CINNABAR);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(lizardcore.tweaks.Toolbelt.TOOLBELT);
            if (lizardcore.tweaks.CopperKnife.COPPER_KNIFE != null) event.accept(lizardcore.tweaks.CopperKnife.COPPER_KNIFE);
            event.accept(lizardcore.tweaks.EarlyGame.FIRESTARTER);
            event.accept(lizardcore.prospect.Prospecting.PROSPECTING_KIT);
            event.accept(lizardcore.prospect.Prospecting.TUNING_FORK);
        }
        if (event.getTabKey() == CreativeModeTabs.COLORED_BLOCKS) {
            lizardcore.blocks.Terracotta.BLOCKS.getEntries().forEach(b -> event.accept(b.get()));
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(BREAD_SLICE);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
