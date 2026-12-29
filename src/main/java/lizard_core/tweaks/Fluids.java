package lizard_core.tweaks;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;

public final class Fluids {
    public static final double JUMP_HEIGHT = 1.25;
    private static final Map<ServerLevel, LongSet> FALLING = new WeakHashMap<>();

    private Fluids() {}

    public static boolean touchesFalling(Entity entity) {
        AABB box = entity.getBoundingBox().deflate(0.001);
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            FluidState fluid = entity.level().getFluidState(pos);
            if (!fluid.isEmpty() && !fluid.isSource() && fluid.hasProperty(FlowingFluid.FALLING) && fluid.getValue(FlowingFluid.FALLING)
                    && pos.getY() + fluid.getHeight(entity.level(), pos) >= box.minY) return true;
        }
        return false;
    }

    public static void placed(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof LiquidBlock && state.getFluidState().isSource()) FALLING.computeIfAbsent(level, l -> new LongOpenHashSet()).add(pos.asLong());
    }

    public static boolean fall(ServerLevel level, BlockPos pos, FluidState fluid, Predicate<BlockState> canHold) {
        LongSet falling = FALLING.get(level);
        if (falling == null || !falling.remove(pos.asLong())) return false;
        BlockState state = level.getBlockState(pos);
        BlockPos below = pos.below();
        if (!fluid.isSource() || !(state.getBlock() instanceof LiquidBlock) || below.getY() < level.getMinBuildHeight()) return false;
        BlockState under = level.getBlockState(below);
        FluidState underFluid = under.getFluidState();
        if (under.getBlock() instanceof LiquidBlock) {
            if (underFluid.isSource() || !underFluid.getType().isSame(fluid.getType())) return false;
        } else if (under.getBlock() instanceof LiquidBlockContainer || !canHold.test(under)) {
            return false;
        } else if (!under.isAir()) {
            level.destroyBlock(below, true);
        }
        falling.add(below.asLong());
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(below, state, 3);
        return true;
    }
}
