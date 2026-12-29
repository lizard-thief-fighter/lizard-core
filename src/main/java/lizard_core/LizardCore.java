package lizard_core;

import lizard_core.data.FeatureCondition;
import lizard_core.food.FoodGroups;
import lizard_core.loot.FreshCopperModifier;
import lizard_core.loot.RemoveDropsModifier;
import lizard_core.mobs.MobTweaks;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import lizard_core.perf.Leaks;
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
    public static final String MOD_ID = "lizard_core";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredItem<Item> TOOL_HANDLE = ITEMS.registerSimpleItem("tool_handle");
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
        lizard_core.mining.Mining.register(modBus);
        lizard_core.mobs.Spiders.register(modBus);
        lizard_core.mobs.Weapons.register(modBus);
        lizard_core.combat.Parrying.register(modBus);
        lizard_core.combat.Hitboxes.register(modBus);
        lizard_core.combat.EnemyProjectiles.register();
        lizard_core.prospect.Prospecting.register(modBus);
        lizard_core.tweaks.TweakEvents.register();
        lizard_core.tweaks.Toolbelt.register(modBus);
        lizard_core.tweaks.HandRules.register();
        lizard_core.tweaks.FallDamage.register();
        lizard_core.tweaks.EarlyGame.register();
        lizard_core.tweaks.Rubber.register();
        lizard_core.tweaks.CopperKnife.register();
        lizard_core.tweaks.Adzes.register(modBus);
        lizard_core.tweaks.PortalCompass.register(modBus);
        lizard_core.tweaks.Workstations.register(modBus);
        lizard_core.blocks.Terracotta.register(modBus);
        modBus.addListener(LizardCore::addToCreativeTabs);
        if (Features.on("food_groups")) FoodGroups.register(modBus);
        if (Features.on("leak_fixes")) Leaks.register();
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(lizard_core.tweaks.EarlyGame.MUD_COB);
            event.accept(lizard_core.tweaks.EarlyGame.MUD_BRICK);
            event.accept(TOOL_HANDLE);
            event.accept(lizard_core.tweaks.Rubber.RUBBER);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(lizard_core.tweaks.Toolbelt.TOOLBELT);
            if (lizard_core.tweaks.CopperKnife.COPPER_KNIFE != null) event.accept(lizard_core.tweaks.CopperKnife.COPPER_KNIFE);
            event.accept(lizard_core.tweaks.EarlyGame.FIRESTARTER);
            event.accept(lizard_core.prospect.Prospecting.PROSPECTING_KIT);
            event.accept(lizard_core.prospect.Prospecting.TUNING_FORK);
        }
        if (event.getTabKey() == CreativeModeTabs.COLORED_BLOCKS) {
            lizard_core.blocks.Terracotta.BLOCKS.getEntries().forEach(b -> event.accept(b.get()));
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(BREAD_SLICE);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
