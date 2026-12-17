package lizard_core.quill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

public record QuillSearch(String dim, int x, int z, int ring, int cursor, Optional<BlockPos> best, Optional<ResourceLocation> bestId) {
    static final int STRUCTURE_RINGS = 50, STRUCTURE_BUDGET = 24;

    static final int BIOME_STEP = 64, BIOME_RINGS = 100, BIOME_BUDGET = 32;

    public static final Codec<QuillSearch> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("dim").forGetter(QuillSearch::dim),
            Codec.INT.fieldOf("x").forGetter(QuillSearch::x),
            Codec.INT.fieldOf("z").forGetter(QuillSearch::z),
            Codec.INT.fieldOf("ring").forGetter(QuillSearch::ring),
            Codec.INT.fieldOf("cursor").forGetter(QuillSearch::cursor),
            BlockPos.CODEC.optionalFieldOf("best").forGetter(QuillSearch::best),
            ResourceLocation.CODEC.optionalFieldOf("best_id").forGetter(QuillSearch::bestId)
    ).apply(i, QuillSearch::new));

    public static QuillSearch start(ServerLevel level, BlockPos pos) {
        return new QuillSearch(level.dimension().location().toString(), pos.getX(), pos.getZ(), 0, 0, Optional.empty(), Optional.empty());
    }

    public sealed interface Result permits Running, Found, Missing {}
    public record Running(QuillSearch next) implements Result {}
    public record Found(BlockPos pos, Optional<Holder<Structure>> structure) implements Result {}
    public record Missing() implements Result {}

    static boolean possible(ServerLevel level, QuillTarget t) {
        if (!t.biome()) return !placements(level, t).isEmpty();
        var set = t.biomes(level.registryAccess());
        if (set.isEmpty()) return false;
        var possible = level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
        for (Holder<Biome> b : set.get()) if (possible.contains(b)) return true;
        return false;
    }

    public Result step(ServerLevel level, QuillTarget t) {
        return t.biome() ? stepBiome(level, t) : stepStructure(level, t);
    }

    public float progress(QuillTarget t) {
        return Math.min(1f, (float) ring / (t.biome() ? BIOME_RINGS : STRUCTURE_RINGS));
    }

    static List<int[]> perimeter(int r) {
        List<int[]> out = new ArrayList<>(Math.max(1, 8 * r));
        for (int j = -r; j <= r; j++) {
            boolean edge = j == -r || j == r;
            for (int k = -r; k <= r; k++) {
                if (edge || k == -r || k == r) out.add(new int[]{j, k});
            }
        }
        return out;
    }

    private Result stepBiome(ServerLevel level, QuillTarget t) {
        var set = t.biomes(level.registryAccess());
        if (set.isEmpty()) return new Missing();
        HolderSet<Biome> biomes = set.get();
        ChunkGenerator gen = level.getChunkSource().getGenerator();
        var random = level.getChunkSource().randomState();

        int ring = this.ring, cursor = this.cursor;
        Optional<BlockPos> best = this.best;
        List<int[]> per = perimeter(ring);
        for (int n = 0; n < BIOME_BUDGET; n++) {
            if (cursor >= per.size()) {
                if (best.isPresent()) return new Found(best.get(), Optional.empty());
                ring++;
                cursor = 0;
                if (ring > BIOME_RINGS) return new Missing();
                per = perimeter(ring);
            }
            int[] off = per.get(cursor++);
            int bx = x + off[0] * BIOME_STEP, bz = z + off[1] * BIOME_STEP;

            int by = gen.getBaseHeight(bx, bz, Heightmap.Types.WORLD_SURFACE_WG, level, random);
            Holder<Biome> b = level.getUncachedNoiseBiome(QuartPos.fromBlock(bx), QuartPos.fromBlock(by), QuartPos.fromBlock(bz));
            if (!biomes.contains(b)) continue;
            BlockPos pos = new BlockPos(bx, by, bz);
            if (best.isEmpty() || dist(pos) < dist(best.get())) best = Optional.of(pos);
        }
        return new Running(new QuillSearch(dim, x, z, ring, cursor, best, Optional.empty()));
    }

    private long dist(BlockPos p) {
        long dx = p.getX() - x, dz = p.getZ() - z;
        return dx * dx + dz * dz;
    }

    static List<Map.Entry<RandomSpreadStructurePlacement, Set<Holder<Structure>>>> placements(ServerLevel level, QuillTarget t) {
        var set = t.structures(level.registryAccess());
        if (set.isEmpty()) return List.of();
        Map<RandomSpreadStructurePlacement, Set<Holder<Structure>>> map = new LinkedHashMap<>();
        ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
        for (Holder<Structure> h : set.get()) {
            for (StructurePlacement p : state.getPlacementsForStructure(h)) {
                if (p instanceof RandomSpreadStructurePlacement r) map.computeIfAbsent(r, k -> new LinkedHashSet<>()).add(h);
            }
        }
        return new ArrayList<>(map.entrySet());
    }

    private Result stepStructure(ServerLevel level, QuillTarget t) {
        var list = placements(level, t);
        if (list.isEmpty()) return new Missing();
        long seed = level.getChunkSource().getGeneratorState().getLevelSeed();
        StructureManager sm = level.structureManager();
        var reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        int cx = SectionPos.blockToSectionCoord(x), cz = SectionPos.blockToSectionCoord(z);

        int ring = this.ring, cursor = this.cursor;
        Optional<BlockPos> best = this.best;
        Optional<ResourceLocation> bestId = this.bestId;
        List<int[]> per = perimeter(ring);

        for (int n = 0; n < STRUCTURE_BUDGET; n++) {
            if (cursor >= per.size() * list.size()) {
                if (best.isPresent()) {
                    var h = reg.getHolder(bestId.get());
                    if (h.isEmpty()) return new Missing();
                    return new Found(best.get(), Optional.of(h.get()));
                }
                ring++;
                cursor = 0;
                if (ring > STRUCTURE_RINGS) return new Missing();
                per = perimeter(ring);
            }
            var entry = list.get(cursor / per.size());
            int[] off = per.get(cursor % per.size());
            cursor++;
            RandomSpreadStructurePlacement p = entry.getKey();
            ChunkPos cp = p.getPotentialStructureChunk(seed, cx + p.spacing() * off[0], cz + p.spacing() * off[1]);
            for (Holder<Structure> h : entry.getValue()) {
                if (sm.checkStructurePresence(cp, h.value(), p, true) == StructureCheckResult.START_NOT_PRESENT) continue;
                ChunkAccess chunk = level.getChunk(cp.x, cp.z, ChunkStatus.STRUCTURE_STARTS);
                StructureStart start = sm.getStartForStructure(SectionPos.bottomOf(chunk), h.value(), chunk);

                if (start == null || !start.isValid() || !start.canBeReferenced()) continue;
                BlockPos pos = p.getLocatePos(start.getChunkPos());
                if (best.isEmpty() || dist(pos) < dist(best.get())) {
                    best = Optional.of(pos);
                    bestId = h.unwrapKey().map(k -> k.location());
                }
                break;
            }
        }
        return new Running(new QuillSearch(dim, x, z, ring, cursor, best, bestId));
    }

    static void reference(ServerLevel level, BlockPos pos, Holder<Structure> h) {
        StructureManager sm = level.structureManager();
        ChunkAccess chunk = level.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), ChunkStatus.STRUCTURE_STARTS);
        StructureStart start = sm.getStartForStructure(SectionPos.bottomOf(chunk), h.value(), chunk);
        if (start != null && start.isValid() && start.canBeReferenced()) sm.addReference(start);
    }
}
