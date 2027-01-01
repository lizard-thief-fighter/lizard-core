package lizardcore.tweaks;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;

class RecipeCosts {
    static final double EPSILON = 1.0E-6;

    record Source(Item result, int count, List<Item[]> ingredients, RecipeType<?> type) {}

    private final double[] weights;
    private final double[] none;
    private final Map<Item, double[]> costs = new IdentityHashMap<>();

    RecipeCosts(double[] weights) {
        this.weights = weights;
        this.none = new double[weights.length];
    }

    static List<Source> sources(Iterable<RecipeHolder<?>> recipes, HolderLookup.Provider registries, TagKey<Item> ignored) {
        List<Source> sources = new ArrayList<>();
        for (RecipeHolder<?> holder : recipes) {
            Source source = source(holder.value(), registries, ignored);
            if (source != null) sources.add(source);
        }
        return sources;
    }

    private static Source source(Recipe<?> recipe, HolderLookup.Provider registries, TagKey<Item> ignored) {
        try {
            ItemStack result = recipe.getResultItem(registries);
            if (result == null || result.isEmpty()) return null;
            List<Ingredient> ingredients = recipe instanceof SmithingTransformRecipe smithing
                    ? List.of(smithing.template, smithing.base, smithing.addition)
                    : recipe.getIngredients();
            List<Item[]> options = new ArrayList<>();
            for (Ingredient ingredient : ingredients) {
                Item[] items = Arrays.stream(ingredient.getItems()).map(ItemStack::getItem).distinct().toArray(Item[]::new);
                if (Arrays.stream(items).anyMatch(i -> i.builtInRegistryHolder().is(ignored))) return null;
                if (items.length > 0) options.add(items);
                else if (!ingredient.isEmpty()) return null;
            }
            return options.isEmpty() ? null : new Source(result.getItem(), result.getCount(), options, recipe.getType());
        } catch (RuntimeException e) {
            return null;
        }
    }

    void fix(Item item, int kind, double amount) {
        double[] cost = new double[weights.length];
        cost[kind] = amount;
        costs.putIfAbsent(item, cost);
    }

    boolean has(Item item) {
        return costs.containsKey(item);
    }

    double[] get(Item item) {
        return costs.getOrDefault(item, none);
    }

    Map<Item, double[]> all() {
        return costs;
    }

    double worth(double[] cost) {
        double worth = 0.0;
        for (int i = 0; i < weights.length; i++) worth += cost[i] * weights[i];
        return worth;
    }

    void solve(List<Source> recipes) {
        Set<Item> fixed = Set.copyOf(costs.keySet());
        List<Source> sources = recipes.stream().filter(s -> !fixed.contains(s.result())).toList();
        Set<Item> pending = new HashSet<>();
        for (Source source : sources) pending.add(source.result());
        relax(sources, pending);
        for (Set<Item> loops = loops(sources, pending); !loops.isEmpty(); loops = loops(sources, pending)) {
            for (Item item : loops) costs.put(item, none);
            relax(sources, pending);
        }
    }

    protected double[] tie(double[] first, double[] second) {
        return first;
    }

    private void relax(List<Source> sources, Set<Item> pending) {
        for (int pass = 0; pass < 64; pass++) {
            boolean changed = false;
            for (Source source : sources) {
                double[] cost = cost(source, pending);
                if (cost == null) continue;
                double[] old = costs.get(source.result());
                if (old != null && worth(old) <= worth(cost) + EPSILON) continue;
                costs.put(source.result(), cost);
                changed = true;
            }
            if (!changed) return;
        }
    }

    private Set<Item> loops(List<Source> sources, Set<Item> pending) {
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

    private double[] cost(Source source, Set<Item> pending) {
        double[] total = new double[weights.length];
        for (Item[] options : source.ingredients()) {
            double[] cheapest = null;
            for (Item item : options) {
                double[] cost = item.hasCraftingRemainingItem() ? none : costs.get(item);
                if (cost == null && !pending.contains(item)) cost = none;
                if (cost == null) continue;
                if (cheapest == null || worth(cost) < worth(cheapest) - EPSILON) cheapest = cost;
                else if (worth(cost) < worth(cheapest) + EPSILON) cheapest = tie(cheapest, cost);
            }
            if (cheapest == null) return null;
            for (int i = 0; i < total.length; i++) total[i] += cheapest[i];
        }
        for (int i = 0; i < total.length; i++) total[i] /= source.count();
        return total;
    }
}
