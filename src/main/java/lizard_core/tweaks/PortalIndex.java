package lizard_core.tweaks;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.saveddata.SavedData;

public final class PortalIndex extends SavedData {
    private static final String NAME = "lizard_core_portals";
    private static final String KEY = "positions";

    private final Long2ObjectMap<LongSet> chunks = new Long2ObjectOpenHashMap<>();

    public static PortalIndex get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(PortalIndex::new, PortalIndex::load), NAME);
    }

    private static PortalIndex load(CompoundTag tag, HolderLookup.Provider registries) {
        PortalIndex index = new PortalIndex();
        for (long pos : tag.getLongArray(KEY)) index.chunks.computeIfAbsent(ChunkPos.asLong(BlockPos.of(pos)), k -> new LongOpenHashSet()).add(pos);
        return index;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        LongSet all = new LongOpenHashSet();
        chunks.values().forEach(all::addAll);
        tag.putLongArray(KEY, all.toLongArray());
        return tag;
    }

    public void add(BlockPos pos) {
        if (chunks.computeIfAbsent(ChunkPos.asLong(pos), k -> new LongOpenHashSet()).add(pos.asLong())) setDirty();
    }

    public void remove(BlockPos pos) {
        long chunk = ChunkPos.asLong(pos);
        LongSet set = chunks.get(chunk);
        if (set == null || !set.remove(pos.asLong())) return;
        if (set.isEmpty()) chunks.remove(chunk);
        setDirty();
    }

    public void scan(ChunkAccess chunk, Block block) {
        LongSet found = new LongOpenHashSet();
        LevelChunkSection[] sections = chunk.getSections();
        ChunkPos at = chunk.getPos();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (section.hasOnlyAir() || !section.maybeHas(state -> state.is(block))) continue;
            int minY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            for (int y = 0; y < 16; y++)
                for (int z = 0; z < 16; z++)
                    for (int x = 0; x < 16; x++)
                        if (section.getBlockState(x, y, z).is(block)) found.add(BlockPos.asLong(at.getMinBlockX() + x, minY + y, at.getMinBlockZ() + z));
        }
        LongSet known = chunks.get(at.toLong());
        if (found.isEmpty() ? known == null : found.equals(known)) return;
        if (found.isEmpty()) chunks.remove(at.toLong());
        else chunks.put(at.toLong(), found);
        setDirty();
    }

    public BlockPos nearest(BlockPos from) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        long best = 0;
        double bestDistance = Double.MAX_VALUE;
        for (LongSet set : chunks.values()) {
            for (LongIterator it = set.iterator(); it.hasNext(); ) {
                long pos = it.nextLong();
                double distance = cursor.set(pos).distSqr(from);
                if (distance >= bestDistance) continue;
                best = pos;
                bestDistance = distance;
            }
        }
        return bestDistance == Double.MAX_VALUE ? null : BlockPos.of(best);
    }
}
