package lizard_core.tweaks;

import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class Sconces {
    private static final String OUT = "extinguished_";
    private static final Map<String, String> SWAPS = Map.of(
            "sconce_torch", "sconce",
            "sconce_wall_torch", "sconce_wall",
            "sconce_soul_torch", "sconce_soul",
            "sconce_soul_wall_torch", "sconce_wall_soul");

    private Sconces() {}

    public static BlockState swap(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!id.getNamespace().equals("nomansland")) return state;
        boolean lit = !id.getPath().startsWith(OUT);
        String target = SWAPS.get(lit ? id.getPath() : id.getPath().substring(OUT.length()));
        if (target == null) return state;
        Block block = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("supplementaries", target)).orElse(null);
        if (block == null) return state;
        BlockState out = block.defaultBlockState().trySetValue(BlockStateProperties.LIT, lit);
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            out = out.trySetValue(BlockStateProperties.HORIZONTAL_FACING, state.getValue(BlockStateProperties.HORIZONTAL_FACING));
        }
        return out;
    }
}
