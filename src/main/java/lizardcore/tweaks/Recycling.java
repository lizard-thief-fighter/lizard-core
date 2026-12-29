package lizardcore.tweaks;

import com.mojang.logging.LogUtils;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lizardcore.Features;
import lizardcore.LizardCore;
import net.minecraft.core.HolderLookup;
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
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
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
    private static final double EPSILON = 1.0E-6;

    private enum Metal {
        NETHERITE(1000), ELECTRUM(60, "electrum", "brass"), GOLD(40), IRON(10), ZINC(8), COPPER(5), LEAD(3);

        final int worth;
        final String[] names;

        Metal(int worth, String... names) {
            this.worth = worth;
            this.names = names.length == 0 ? new String[] {name().toLowerCase(java.util.Locale.ROOT)} : names;
        }
    }

    private record Source(Item result, int count, List<Item[]> ingredients) {}

    private static final int METALS = Metal.values().length;
    private static final double[] NONE = new double[METALS];

    private Recycling() {}

    public static void register() {
        if (!Features.on("metal_recycling")) return;
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ServerAboutToStartEvent e) -> generate(e.getServer()));
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (OnDatapackSyncEvent e) -> {
            if (e.getPlayer() == null) generate(e.getPlayerList().getServer());
        });
    }

    private static void generate(MinecraftServer server) {
        generate(server.getRecipeManager(), server.registryAccess());
    }

    private static void generate(RecipeManager manager, HolderLookup.Provider registries) {
        Map<Item, double[]> costs = new IdentityHashMap<>();
        Set<Item> materials = new HashSet<>();
        for (Metal metal : Metal.values()) {
            for (String name : metal.names) {
                material(costs, materials, metal, "nuggets/" + name, 1, true);
                material(costs, materials, metal, "ingots/" + name, 9, true);
                material(costs, materials, metal, "storage_blocks/" + name, 81, true);
                material(costs, materials, metal, "plates/" + name, 9, false);
            }
        }
        Set<Item> fixed = Set.copyOf(costs.keySet());

        List<Source> sources = new ArrayList<>();
        Set<Item> blasted = new HashSet<>();
        for (RecipeHolder<?> holder : manager.getRecipes()) {
            Recipe<?> recipe = holder.value();
            if (recipe.getType() == RecipeType.BLASTING) {
                for (Ingredient ingredient : recipe.getIngredients()) for (ItemStack stack : ingredient.getItems()) blasted.add(stack.getItem());
            }
            Source source = source(recipe, registries);
            if (source != null && !fixed.contains(source.result())) sources.add(source);
        }

        Set<Item> pending = new HashSet<>();
        for (Source source : sources) pending.add(source.result());
        relax(sources, costs, pending);
        for (Set<Item> loops = loops(sources, costs, pending); !loops.isEmpty(); loops = loops(sources, costs, pending)) {
            for (Item item : loops) costs.put(item, NONE);
            relax(sources, costs, pending);
        }

        List<RecipeHolder<?>> recipes = new ArrayList<>(manager.getRecipes());
        int made = 0;
        for (Map.Entry<Item, double[]> entry : costs.entrySet()) {
            Item item = entry.getKey();
            if (materials.contains(item) || blasted.contains(item) || excluded(item)) continue;
            ItemStack result = result(entry.getValue());
            if (result.isEmpty()) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            recipes.add(new RecipeHolder<>(LizardCore.id("recycling/" + id.getNamespace() + "/" + id.getPath()),
                    new BlastingRecipe("", CookingBookCategory.MISC, Ingredient.of(item), result, 0.0F, 100)));
            made++;
        }
        manager.replaceRecipes(recipes);
        LOGGER.info("Made {} metal recycling recipes", made);
    }

    private static TagKey<Item> common(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
    }

    private static void material(Map<Item, double[]> costs, Set<Item> materials, Metal metal, String tag, int nuggets, boolean raw) {
        for (var holder : BuiltInRegistries.ITEM.getTagOrEmpty(common(tag))) {
            double[] cost = new double[METALS];
            cost[metal.ordinal()] = nuggets;
            costs.putIfAbsent(holder.value(), cost);
            if (raw) materials.add(holder.value());
        }
    }

    private static Source source(Recipe<?> recipe, HolderLookup.Provider registries) {
        try {
            ItemStack result = recipe.getResultItem(registries);
            if (result == null || result.isEmpty()) return null;
            List<Ingredient> ingredients = recipe instanceof SmithingTransformRecipe smithing
                    ? List.of(smithing.template, smithing.base, smithing.addition)
                    : recipe.getIngredients();
            List<Item[]> options = new ArrayList<>();
            for (Ingredient ingredient : ingredients) {
                Item[] items = Arrays.stream(ingredient.getItems()).map(ItemStack::getItem).distinct().toArray(Item[]::new);
                if (Arrays.stream(items).anyMatch(i -> i.builtInRegistryHolder().is(IGNORED_SOURCES))) return null;
                if (items.length > 0) options.add(items);
                else if (!ingredient.isEmpty()) return null;
            }
            return options.isEmpty() ? null : new Source(result.getItem(), result.getCount(), options);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static void relax(List<Source> sources, Map<Item, double[]> costs, Set<Item> pending) {
        for (int pass = 0; pass < 64; pass++) {
            boolean changed = false;
            for (Source source : sources) {
                double[] cost = cost(source, costs, pending);
                if (cost == null) continue;
                double[] old = costs.get(source.result());
                if (old != null && worth(old) <= worth(cost) + EPSILON) continue;
                costs.put(source.result(), cost);
                changed = true;
            }
            if (!changed) return;
        }
    }

    private static Set<Item> loops(List<Source> sources, Map<Item, double[]> costs, Set<Item> pending) {
        Map<Item, Set<Item>> blockers = new IdentityHashMap<>();
        for (Source source : sources) {
            if (costs.containsKey(source.result())) continue;
            Set<Item> set = blockers.computeIfAbsent(source.result(), i -> new HashSet<>());
            for (Item[] options : source.ingredients()) {
                if (Arrays.stream(options).allMatch(i -> pending.contains(i) && !costs.containsKey(i) && !i.hasCraftingRemainingItem())) set.addAll(Arrays.asList(options));
            }
        }
        Map<Item, Set<Item>> reach = new IdentityHashMap<>();
        for (Item item : blockers.keySet()) {
            Set<Item> seen = new HashSet<>();
            Deque<Item> open = new ArrayDeque<>(blockers.get(item));
            while (!open.isEmpty()) {
                Item next = open.pop();
                if (seen.add(next)) open.addAll(blockers.getOrDefault(next, Set.of()));
            }
            reach.put(item, seen);
        }
        Set<Item> loops = new HashSet<>();
        reach.forEach((item, seen) -> {
            if (seen.stream().allMatch(other -> reach.getOrDefault(other, Set.of()).contains(item))) loops.add(item);
        });
        return loops;
    }

    private static double[] cost(Source source, Map<Item, double[]> costs, Set<Item> pending) {
        double[] total = new double[METALS];
        for (Item[] options : source.ingredients()) {
            double[] cheapest = null;
            for (Item item : options) {
                double[] cost = item.hasCraftingRemainingItem() ? NONE : costs.get(item);
                if (cost == null && !pending.contains(item)) cost = NONE;
                if (cost != null && (cheapest == null || worth(cost) < worth(cheapest))) cheapest = cost;
            }
            if (cheapest == null) return null;
            for (int i = 0; i < METALS; i++) total[i] += cheapest[i];
        }
        for (int i = 0; i < METALS; i++) total[i] /= source.count();
        return total;
    }

    private static double worth(double[] cost) {
        double worth = 0.0;
        for (Metal metal : Metal.values()) worth += cost[metal.ordinal()] * metal.worth;
        return worth;
    }

    private static boolean excluded(Item item) {
        return item == Items.AIR || item.hasCraftingRemainingItem() || item.components().has(DataComponents.FOOD) || item.builtInRegistryHolder().is(NOT_RECYCLABLE);
    }

    private static ItemStack result(double[] cost) {
        for (Metal metal : Metal.values()) {
            double nuggets = cost[metal.ordinal()] + EPSILON;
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
