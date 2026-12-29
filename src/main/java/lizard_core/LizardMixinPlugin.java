package lizard_core;

import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class LizardMixinPlugin implements IMixinConfigPlugin {
    private static final String PACKAGE = "lizard_core.mixin.";

    private static final Map<String, String> FEATURE = Map.ofEntries(
            Map.entry("StrongholdPortalRoomMixin", "no_stronghold_portal_room"),
            Map.entry("perf.BiomeSourceLocateMixin", "fast_locate"),
            Map.entry("perf.ChunkGeneratorLocateMixin", "fast_locate"),
            Map.entry("perf.MapItemBiomePreviewMixin", "fast_locate"),
            Map.entry("perf.ClimateSamplerMixin", "climate_cache"),
            Map.entry("perf.ServerRecipeBookMixin", "no_recipe_book"),
            Map.entry("perf.ServerPlayerRecipeMixin", "no_recipe_book"),
            Map.entry("perf.ServerAdvancementManagerRecipeFilterMixin", "no_recipe_book"),
            Map.entry("perf.RecipeBookMixin", "no_recipe_book"),
            Map.entry("tweaks.ItemStackBrokenMixin", "broken_items"),
            Map.entry("tweaks.MobInteractBrokenToolMixin", "broken_items"),
            Map.entry("tweaks.CreeperBrokenIgniterMixin", "broken_items"),
            Map.entry("tweaks.PathMakingBrokenToolMixin", "broken_items"),
            Map.entry("tweaks.CuttingBoardBrokenToolMixin", "broken_items"),
            Map.entry("tweaks.TorchflowerLightMixin", "torchflower_light"),
            Map.entry("tweaks.PottedTorchflowerLightMixin", "torchflower_light"),
            Map.entry("tweaks.MonsterSunlitLeavesMixin", "sunlit_leaves"),
            Map.entry("tweaks.NoAdvancementsMixin", "no_advancements"),
            Map.entry("tweaks.ArrowGravityMixin", "sniping"),
            Map.entry("toolbelt.InventoryMenuMixin", "toolbelt"),
            Map.entry("tweaks.KilnBlockEntityMixin", "early_game"),
            Map.entry("tweaks.KilnMenuMixin", "early_game"),
            Map.entry("mining.FlintTierOresMixin", "early_game"),
            Map.entry("mining.DrillTierMixin", "drill_mining_level"),
            Map.entry("mining.ContraptionDrillTierMixin", "drill_mining_level"),
            Map.entry("client.toolbelt.InventoryScreenMixin", "toolbelt"),
            Map.entry("client.SmithingScreenMixin", "smithing_table_cleanup"),
            Map.entry("tweaks.BowSpreadMixin", "bow_draw"),
            Map.entry("tweaks.ArrowDamageMixin", "arrow_damage"),
            Map.entry("tweaks.AdzeMixin", "adzes"),
            Map.entry("tweaks.StructureSconceMixin", "sconce_swap"),
            Map.entry("tweaks.WorldgenTorchMixin", "sconce_swap"),
            Map.entry("tweaks.FluidClimbingMixin", "no_fluid_climbing"),
            Map.entry("tweaks.BucketPlacingMixin", "placed_fluids_fall"),
            Map.entry("tweaks.PlacedFluidMixin", "placed_fluids_fall"),
            Map.entry("tweaks.TorchPlacingMixin", "no_torch_placing"),
            Map.entry("tweaks.RecyclingMixin", "metal_recycling"),
            Map.entry("client.tweaks.DebugKeysMixin", "no_debug_screen"),
            Map.entry("client.tweaks.DebugScreenMixin", "no_debug_screen"),
            Map.entry("tweaks.TimberFrameAdzeMixin", "adzes"),
            Map.entry("tweaks.DispenserAdzeRegisterMixin", "adzes"),
            Map.entry("tweaks.DispenserAdzeUseMixin", "adzes"),
            Map.entry("tweaks.PortalChangeMixin", "portal_compasses"),
            Map.entry("tweaks.AxeAbilitiesMixin", "adzes"),
            Map.entry("tweaks.CogwheelIngotMixin", "metal_cogwheels"),
            Map.entry("client.tweaks.CogwheelMetalModelMixin", "metal_cogwheels"),
            Map.entry("combat.ProjectileUtilHitboxMixin", "full_hitboxes"),
            Map.entry("combat.InteractHitboxMixin", "full_hitboxes"),
            Map.entry("combat.MobReachHitboxMixin", "full_hitboxes"),
            Map.entry("prospect.ConfiguredFeatureIndexMixin", "tuning_fork"),
            Map.entry("prospect.OreVeinIndexMixin", "tuning_fork"),
            Map.entry("tweaks.ProjectileSpeedMixin", "projectile_speed"),
            Map.entry("tweaks.CrossbowSpeedMixin", "projectile_speed"),
            Map.entry("combat.EnemyProjectileGravityMixin", "projectile_speed"),
            Map.entry("client.OptionsMixin", "default_options"),
            Map.entry("client.tweaks.ClientRecipeBookMixin", "no_recipe_book"),
            Map.entry("client.tweaks.InBedChatScreenTipsMixin", "sleep_tips"),
            Map.entry("client.tweaks.ChatComponentInBedMixin", "sleep_tips"),
            Map.entry("client.tweaks.LambDynLightsEngineMixin", "leak_fixes"),
            Map.entry("client.tweaks.LambDynLightsToClearMixin", "leak_fixes"));

    private static final Map<String, String> NEEDS = Map.ofEntries(
            Map.entry("mining.DrillTierMixin", "create"),
            Map.entry("mining.ContraptionDrillTierMixin", "create"),
            Map.entry("tweaks.PathMakingBrokenToolMixin", "nomansland"),
            Map.entry("tweaks.CuttingBoardBrokenToolMixin", "farmersdelight"),
            Map.entry("tweaks.TimberFrameAdzeMixin", "supplementaries"),
            Map.entry("tweaks.DispenserAdzeRegisterMixin", "supplementaries"),
            Map.entry("tweaks.DispenserAdzeUseMixin", "supplementaries"),
            Map.entry("prospect.OreVeinIndexMixin", "nomansland"),
            Map.entry("tweaks.CogwheelIngotMixin", "bits_n_bobs"),
            Map.entry("client.tweaks.CogwheelMetalModelMixin", "bits_n_bobs"),
            Map.entry("client.tweaks.LambDynLightsEngineMixin", "lambdynlights"),
            Map.entry("client.tweaks.LambDynLightsToClearMixin", "lambdynlights"));

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String name = mixinClassName.startsWith(PACKAGE) ? mixinClassName.substring(PACKAGE.length()) : mixinClassName;
        String mod = NEEDS.get(name);
        if (mod != null && FMLLoader.getLoadingModList().getModFileById(mod) == null) return false;
        String key = FEATURE.get(name);
        return key == null || Features.on(key);
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
