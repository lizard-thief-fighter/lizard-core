package lizard_core.tweaks;

import lizard_core.LizardCore;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

public final class Rubber {
    public static final DeferredItem<Item> RUBBER = LizardCore.ITEMS.registerSimpleItem("rubber");

    private Rubber() {}

    public static void register() {}
}
