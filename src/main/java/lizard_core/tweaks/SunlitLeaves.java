package lizard_core.tweaks;

import lizard_core.LizardCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public final class SunlitLeaves {
    private SunlitLeaves() {}

    public static final TagKey<Block> TAG = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(LizardCore.MOD_ID, "sunlit_leaves"));

    public static boolean underCanopy(ServerLevelAccessor level, BlockPos pos) {
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
        boolean leaf = false;
        BlockPos.MutableBlockPos p = pos.mutable();
        for (int y = pos.getY() + 1; y < top; y++) {
            p.setY(y);
            BlockState state = level.getBlockState(p);
            if (state.getLightBlock(level, p) == 0) continue;
            if (state.is(TAG)) leaf = true;
            else if (!state.is(BlockTags.LOGS)) return false;
        }
        return leaf;
    }

    public static boolean darkEnoughInOpen(ServerLevelAccessor level, RandomSource random) {
        if (15 > random.nextInt(32)) return false;
        int darken = level.getLevel().isThundering() ? 10 : level.getSkyDarken();
        return 15 - darken <= level.dimensionType().monsterSpawnLightTest().sample(random);
    }
}
