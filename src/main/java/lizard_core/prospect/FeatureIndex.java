package lizard_core.prospect;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lizard_core.LizardCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

public final class FeatureIndex extends SavedData {
    public record Entry(String id, int x, int y, int z) {
        public double distSqr(BlockPos pos) {
            double dx = x - pos.getX(), dy = y - pos.getY(), dz = z - pos.getZ();
            return dx * dx + dy * dy + dz * dz;
        }
    }

    private static final String NAME = LizardCore.MOD_ID + "_feature_index";
    private static final int REGION_SHIFT = 7;
    private static final Map<ResourceKey<Level>, FeatureIndex> LIVE = new ConcurrentHashMap<>();

    private final Map<Long, Set<Entry>> regions = new ConcurrentHashMap<>();

    public static void load(ServerLevel level) {
        LIVE.put(level.dimension(), level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(FeatureIndex::new, FeatureIndex::read, null), NAME));
    }

    public static void unload(ResourceKey<Level> dimension) {
        LIVE.remove(dimension);
    }

    public static FeatureIndex get(ResourceKey<Level> dimension) {
        return LIVE.get(dimension);
    }

    private static long region(int x, int z) {
        return ((long) (x >> REGION_SHIFT) << 32) ^ ((z >> REGION_SHIFT) & 0xFFFFFFFFL);
    }

    public void add(String id, int x, int y, int z) {
        if (regions.computeIfAbsent(region(x, z), k -> ConcurrentHashMap.newKeySet()).add(new Entry(id, x, y, z))) setDirty();
    }

    public List<Entry> near(BlockPos pos, int radius) {
        List<Entry> out = new ArrayList<>();
        int r = radius >> REGION_SHIFT;
        int cx = pos.getX() >> REGION_SHIFT, cz = pos.getZ() >> REGION_SHIFT;
        double max = (double) radius * radius;
        for (int x = cx - r - 1; x <= cx + r + 1; x++) {
            for (int z = cz - r - 1; z <= cz + r + 1; z++) {
                Set<Entry> set = regions.get(((long) x << 32) ^ (z & 0xFFFFFFFFL));
                if (set == null) continue;
                for (Entry e : set) if (e.distSqr(pos) <= max) out.add(e);
            }
        }
        return out;
    }

    private static FeatureIndex read(CompoundTag tag, HolderLookup.Provider provider) {
        FeatureIndex index = new FeatureIndex();
        ListTag ids = tag.getList("ids", Tag.TAG_STRING);
        int[] data = tag.getIntArray("entries");
        for (int i = 0; i + 3 < data.length; i += 4) {
            int id = data[i];
            if (id < 0 || id >= ids.size()) continue;
            String name = ids.getString(id);
            index.regions.computeIfAbsent(region(data[i + 1], data[i + 3]), k -> ConcurrentHashMap.newKeySet())
                    .add(new Entry(name, data[i + 1], data[i + 2], data[i + 3]));
        }
        return index;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        List<String> ids = new ArrayList<>();
        Map<String, Integer> lookup = new java.util.HashMap<>();
        List<Integer> data = new ArrayList<>();
        for (Set<Entry> set : regions.values()) {
            for (Entry e : set) {
                int id = lookup.computeIfAbsent(e.id(), k -> {
                    ids.add(k);
                    return ids.size() - 1;
                });
                data.add(id);
                data.add(e.x());
                data.add(e.y());
                data.add(e.z());
            }
        }
        ListTag list = new ListTag();
        for (String s : ids) list.add(net.minecraft.nbt.StringTag.valueOf(s));
        tag.put("ids", list);
        tag.putIntArray("entries", data);
        return tag;
    }
}
