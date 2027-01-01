package lizardcore.tweaks;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lizardcore.LizardCore;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import org.slf4j.Logger;

final class WoodRecycling {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final TagKey<Item> EXCLUDED = TagKey.create(Registries.ITEM, LizardCore.id("not_wood_recyclable"));
    private static final ResourceLocation CRUSHING = ResourceLocation.fromNamespaceAndPath("create", "crushing");
    private static final ResourceLocation SAWMILL = ResourceLocation.fromNamespaceAndPath("woodworks", "sawmill");
    private static final double MIN_PLANKS = 0.25;
    private static final int ANY = 0;

    private WoodRecycling() {}

    static List<RecipeHolder<?>> recipes(List<RecipeHolder<?>> recipes, List<RecipeCosts.Source> sources, HolderLookup.Provider registries) {
        if (!BuiltInRegistries.RECIPE_TYPE.containsKey(CRUSHING)) return List.of();
        List<Item> planks = new ArrayList<>();
        planks.add(Items.OAK_PLANKS);
        for (var holder : BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.PLANKS)) if (!planks.contains(holder.value())) planks.add(holder.value());

        double[] weights = new double[planks.size() + 1];
        Arrays.fill(weights, 1.0);
        RecipeCosts costs = new RecipeCosts(weights) {
            @Override
            protected double[] tie(double[] first, double[] second) {
                if (Arrays.equals(first, second)) return first;
                double[] any = new double[first.length];
                any[ANY] = worth(first);
                return any;
            }
        };
        for (int i = 0; i < planks.size(); i++) costs.fix(planks.get(i), i + 1, 1.0);
        logs(sources, planks).forEach((log, cost) -> costs.fix(log, cost.plank() + 1, cost.count()));
        Set<Item> raw = new HashSet<>(costs.all().keySet());

        List<RecipeCosts.Source> used = sources.stream()
                .filter(s -> s.result() != Items.STICK || s.ingredients().stream().allMatch(o -> raw.containsAll(Arrays.asList(o))))
                .toList();
        costs.solve(used);
        raw.add(Items.STICK);

        Set<Item> crushed = new HashSet<>();
        for (RecipeHolder<?> holder : recipes) {
            if (!CRUSHING.equals(BuiltInRegistries.RECIPE_TYPE.getKey(holder.value().getType()))) continue;
            for (Ingredient ingredient : holder.value().getIngredients()) for (ItemStack stack : ingredient.getItems()) crushed.add(stack.getItem());
        }

        List<RecipeHolder<?>> made = new ArrayList<>();
        for (Item item : wooden(used, raw)) {
            if (raw.contains(item) || crushed.contains(item) || excluded(item)) continue;
            double[] cost = costs.get(item);
            double amount = costs.worth(cost) + RecipeCosts.EPSILON;
            if (amount < MIN_PLANKS) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            Recipe.CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), crushing(id, planks.get(main(cost)), amount))
                    .resultOrPartial(error -> LOGGER.warn("No wood recycling for {}: {}", id, error))
                    .ifPresent(recipe -> made.add(new RecipeHolder<>(LizardCore.id("wood_recycling/" + id.getNamespace() + "/" + id.getPath()), recipe)));
        }
        LOGGER.info("Made {} wood recycling recipes", made.size());
        return made;
    }

    private record Log(int plank, double count) {}

    private static Map<Item, Log> logs(List<RecipeCosts.Source> sources, List<Item> planks) {
        Map<Item, Log> logs = new HashMap<>();
        for (RecipeCosts.Source source : sources) {
            int plank = planks.indexOf(source.result());
            if (plank < 0 || source.type() != RecipeType.CRAFTING || source.ingredients().size() != 1) continue;
            for (Item item : source.ingredients().getFirst()) {
                var holder = item.builtInRegistryHolder();
                if (!holder.is(ItemTags.LOGS) && !holder.is(ItemTags.BAMBOO_BLOCKS)) continue;
                logs.merge(item, new Log(plank, source.count()), (a, b) -> a.count() <= b.count() ? a : b);
            }
        }
        return logs;
    }

    private static Set<Item> wooden(List<RecipeCosts.Source> sources, Set<Item> raw) {
        Set<Item> wooden = new HashSet<>(raw);
        boolean changed = true;
        while (changed) {
            changed = false;
            for (RecipeCosts.Source source : sources) {
                if (wooden.contains(source.result()) || !crafted(source.type())) continue;
                long wood = source.ingredients().stream().filter(o -> wooden.containsAll(Arrays.asList(o))).count();
                int total = source.ingredients().size();
                boolean worn = source.result().components().has(DataComponents.MAX_DAMAGE);
                if (worn ? wood == total : wood * 2 > total) changed |= wooden.add(source.result());
            }
        }
        return wooden;
    }

    private static boolean crafted(RecipeType<?> type) {
        return type == RecipeType.CRAFTING || type == RecipeType.STONECUTTING || SAWMILL.equals(BuiltInRegistries.RECIPE_TYPE.getKey(type));
    }

    private static boolean excluded(Item item) {
        return item == Items.AIR || item.hasCraftingRemainingItem() || item.components().has(DataComponents.FOOD) || item.builtInRegistryHolder().is(EXCLUDED);
    }

    private static int main(double[] cost) {
        int best = ANY;
        for (int i = 1; i < cost.length; i++) if (cost[i] > (best == ANY ? 0.0 : cost[best])) best = i;
        return Math.max(best - 1, 0);
    }

    private static JsonObject crushing(ResourceLocation input, Item plank, double amount) {
        String output = BuiltInRegistries.ITEM.getKey(plank).toString();
        int whole = Math.min((int) amount, 64);
        double chance = whole == 64 ? 0.0 : Math.floor((amount - whole) * 100.0) / 100.0;
        JsonArray results = new JsonArray();
        if (whole > 0) {
            JsonObject result = new JsonObject();
            result.addProperty("id", output);
            result.addProperty("count", whole);
            results.add(result);
        }
        if (chance > 0.0) {
            JsonObject result = new JsonObject();
            result.addProperty("id", output);
            result.addProperty("chance", chance);
            results.add(result);
        }
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", input.toString());
        JsonArray ingredients = new JsonArray();
        ingredients.add(ingredient);
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", CRUSHING.toString());
        recipe.add("ingredients", ingredients);
        recipe.add("results", results);
        recipe.addProperty("processing_time", 150);
        return recipe;
    }
}
