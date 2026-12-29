package lizard_core.tweaks;

import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class Sconces {
    private static final String OUT = "extinguished_";
    private static final Map<String, String> SWAPS = Map.of(
            "sconce_torch", "sconce",
            "sconce_wall_torch", "sconce_wall",
            "sconce_soul_torch", "sconce_soul",
            "sconce_soul_wall_torch", "sconce_wall_soul");

    private static final Map<Block, String> TORCHES = Map.of(
            Blocks.TORCH, "sconce",
            Blocks.WALL_TORCH, "sconce_wall",
            Blocks.SOUL_TORCH, "sconce_soul",
            Blocks.SOUL_WALL_TORCH, "sconce_wall_soul");

    private Sconces() {}

    public static BlockState swapTorch(BlockState state) {
        String target = state.getBlock() instanceof TorchBlock ? TORCHES.get(state.getBlock()) : null;
        return target == null ? state : sconce(state, target, true);
    }

    public static BlockState swap(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!id.getNamespace().equals("nomansland")) return state;
        boolean lit = !id.getPath().startsWith(OUT);
        String target = SWAPS.get(lit ? id.getPath() : id.getPath().substring(OUT.length()));
        return target == null ? state : sconce(state, target, lit);
    }

    private static BlockState sconce(BlockState state, String target, boolean lit) {
        Block block = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("supplementaries", target)).orElse(null);
        if (block == null) return state;
        BlockState out = block.defaultBlockState().trySetValue(BlockStateProperties.LIT, lit);
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            out = out.trySetValue(BlockStateProperties.HORIZONTAL_FACING, state.getValue(BlockStateProperties.HORIZONTAL_FACING));
        }
        return out;
    }
}
