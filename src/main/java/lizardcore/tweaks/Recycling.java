package lizardcore.tweaks;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lizardcore.Features;
import lizardcore.LizardCore;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.slf4j.Logger;

public final class Recycling {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final TagKey<Item> NOT_RECYCLABLE = TagKey.create(Registries.ITEM, LizardCore.id("not_recyclable"));
    private static final TagKey<Item> IGNORED_SOURCES = TagKey.create(Registries.ITEM, LizardCore.id("recycling_ignored_sources"));
    private static final double MIN_NUGGETS = 6.0;

    private enum Metal {
        NETHERITE(1000), ELECTRUM(60, "electrum", "brass"), GOLD(40), IRON(10), ZINC(8), COPPER(5), LEAD(3);

        final int worth;
        final String[] names;

        Metal(int worth, String... names) {
            this.worth = worth;
            this.names = names.length == 0 ? new String[] {name().toLowerCase(java.util.Locale.ROOT)} : names;
        }
    }

    private Recycling() {}

    public static void register() {
        if (!Features.on("metal_recycling") && !Features.on("wood_recycling")) return;
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ServerAboutToStartEvent e) -> generate(e.getServer()));
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (OnDatapackSyncEvent e) -> {
            if (e.getPlayer() == null) generate(e.getPlayerList().getServer());
        });
    }

    private static void generate(MinecraftServer server) {
        RecipeManager manager = server.getRecipeManager();
        List<RecipeHolder<?>> recipes = new ArrayList<>(manager.getRecipes());
        List<RecipeCosts.Source> sources = RecipeCosts.sources(recipes, server.registryAccess(), IGNORED_SOURCES);
        List<RecipeHolder<?>> made = new ArrayList<>();
        if (Features.on("metal_recycling")) made.addAll(metal(recipes, sources));
        if (Features.on("wood_recycling")) made.addAll(WoodRecycling.recipes(recipes, sources, server.registryAccess()));
        recipes.addAll(made);
        manager.replaceRecipes(recipes);
    }

    private static List<RecipeHolder<?>> metal(List<RecipeHolder<?>> recipes, List<RecipeCosts.Source> sources) {
        RecipeCosts costs = new RecipeCosts(Arrays.stream(Metal.values()).mapToDouble(m -> m.worth).toArray());
        Set<Item> materials = new HashSet<>();
        for (Metal metal : Metal.values()) {
            for (String name : metal.names) {
                material(costs, materials, metal, "nuggets/" + name, 1, true);
                material(costs, materials, metal, "ingots/" + name, 9, true);
                material(costs, materials, metal, "storage_blocks/" + name, 81, true);
                material(costs, materials, metal, "plates/" + name, 9, false);
            }
        }
        costs.solve(sources);

        Set<Item> blasted = new HashSet<>();
        for (RecipeHolder<?> holder : recipes) {
            if (holder.value().getType() != RecipeType.BLASTING) continue;
            for (Ingredient ingredient : holder.value().getIngredients()) for (ItemStack stack : ingredient.getItems()) blasted.add(stack.getItem());
        }

        List<RecipeHolder<?>> made = new ArrayList<>();
        for (Map.Entry<Item, double[]> entry : costs.all().entrySet()) {
            Item item = entry.getKey();
            if (materials.contains(item) || blasted.contains(item) || excluded(item)) continue;
            ItemStack result = result(entry.getValue());
            if (result.isEmpty()) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            made.add(new RecipeHolder<>(LizardCore.id("recycling/" + id.getNamespace() + "/" + id.getPath()),
                    new BlastingRecipe("", CookingBookCategory.MISC, Ingredient.of(item), result, 0.0F, 100)));
        }
        LOGGER.info("Made {} metal recycling recipes", made.size());
        return made;
    }

    private static TagKey<Item> common(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
    }

    private static void material(RecipeCosts costs, Set<Item> materials, Metal metal, String tag, int nuggets, boolean raw) {
        for (var holder : BuiltInRegistries.ITEM.getTagOrEmpty(common(tag))) {
            costs.fix(holder.value(), metal.ordinal(), nuggets);
            if (raw) materials.add(holder.value());
        }
    }

    private static boolean excluded(Item item) {
        return item == Items.AIR || item.hasCraftingRemainingItem() || item.components().has(DataComponents.FOOD) || item.builtInRegistryHolder().is(NOT_RECYCLABLE);
    }

    private static ItemStack result(double[] cost) {
        for (Metal metal : Metal.values()) {
            double nuggets = cost[metal.ordinal()] + RecipeCosts.EPSILON;
            if (nuggets < MIN_NUGGETS) continue;
            Item item = nuggets >= 9.0 ? first(metal, "ingots/") : first(metal, "nuggets/");
            if (item == Items.AIR) continue;
            int count = (int) (nuggets >= 9.0 ? nuggets / 9.0 : nuggets);
            return new ItemStack(item, Math.min(count, 64));
        }
        return ItemStack.EMPTY;
    }

    private static Item first(Metal metal, String form) {
        for (String name : metal.names) {
            for (var holder : BuiltInRegistries.ITEM.getTagOrEmpty(common(form + name))) return holder.value();
        }
        return Items.AIR;
    }
}
