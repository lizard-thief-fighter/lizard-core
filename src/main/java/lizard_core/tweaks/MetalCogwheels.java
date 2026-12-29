package lizard_core.tweaks;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class MetalCogwheels {
    private MetalCogwheels() {}

    private record Metal(String name, TagKey<Item> ingots, TagKey<Block> blocks) {}

    private static final List<Metal> METALS = List.of(
            metal("iron"), metal("copper"), metal("gold"), metal("lead"),
            metal("zinc"), metal("brass"), metal("netherite"), metal("andesite_alloy"));

    private static Metal metal(String name) {
        return new Metal(name,
                TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/" + name)),
                TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + name)));
    }

    public static ItemStack blockFor(ItemStack ingot) {
        for (Metal metal : METALS) {
            if (!ingot.is(metal.ingots)) continue;
            for (Holder<Block> block : BuiltInRegistries.BLOCK.getTagOrEmpty(metal.blocks)) {
                ItemStack stack = new ItemStack(block.value());
                if (!stack.isEmpty()) return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static String nameOf(BlockState state) {
        for (Metal metal : METALS) {
            if (state.is(metal.blocks)) return metal.name;
        }
        return null;
    }

    public static boolean isMetal(BlockState state) {
        return nameOf(state) != null;
    }
}
