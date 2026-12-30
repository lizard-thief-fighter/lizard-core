package lizardcore.tweaks;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;

public final class DrainedWater {
    private static final Map<ServerLevel, LongSet> DRAINED = new WeakHashMap<>();

    private DrainedWater() {}

    public static void mark(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server) || !server.isLoaded(pos) || !server.getFluidState(pos).is(FluidTags.WATER)) return;
        DRAINED.computeIfAbsent(server, l -> new LongOpenHashSet()).add(pos.asLong());
    }

    public static void forget(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server)) return;
        LongSet drained = DRAINED.get(server);
        if (drained != null) drained.remove(pos.asLong());
    }

    public static boolean contains(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server)) return false;
        LongSet drained = DRAINED.get(server);
        return drained != null && drained.contains(pos.asLong());
    }
}
