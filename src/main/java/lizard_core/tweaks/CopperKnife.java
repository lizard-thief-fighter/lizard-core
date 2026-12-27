package lizard_core.tweaks;

import lizard_core.LizardCore;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredItem;

public final class CopperKnife {
    public static DeferredItem<Item> COPPER_KNIFE;

    private CopperKnife() {}

    public static void register() {
        if (ModList.get().isLoaded("farmersdelight")) COPPER_KNIFE = LizardCore.ITEMS.register("copper_knife", CopperKnife::create);
    }

    private static Item create() {
        try {
            Item.Properties properties = (Item.Properties) Class.forName("vectorwing.farmersdelight.common.registry.ModItems")
                    .getMethod("knifeItem", Tier.class).invoke(null, Tiers.STONE);
            return (Item) Class.forName("vectorwing.farmersdelight.common.item.KnifeItem")
                    .getConstructor(Tier.class, Item.Properties.class).newInstance(Tiers.STONE, properties);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Farmer's Delight knife class changed", e);
        }
    }
}
