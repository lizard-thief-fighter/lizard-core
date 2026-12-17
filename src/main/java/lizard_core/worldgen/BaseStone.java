package lizard_core.worldgen;

import com.mojang.serialization.MapCodec;
import lizard_core.LizardCore;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.SurfaceRules;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class BaseStone {
    private BaseStone() {}

    private static final String[] NAMES = {"calcite", "sandstone", "red_sandstone", "tuff", "limestone", "granite", "diorite", "andesite"};
    private static final TagKey<Biome>[] TAGS = tags();
    private static volatile BlockState[] states;

    private static final Set<ResourceKey<Biome>> REMOVED_CAVES = Set.of(
            cave("andesite_caves"), cave("diorite_caves"), cave("granite_caves"), cave("tuff_caves"));

    private static final int R1 = 3, R2 = 7, NEED = 9;
    private static final int[][] OFFSETS = offsets();

    private static final Map<Climate.Sampler, Climate.Sampler> SURFACE_SAMPLERS = new WeakHashMap<>();
    private static final Map<BiomeSource, Cache> CACHES = new WeakHashMap<>();

    @SuppressWarnings("unchecked")
    private static TagKey<Biome>[] tags() {
        TagKey<Biome>[] t = new TagKey[NAMES.length];
        for (int i = 0; i < NAMES.length; i++) t[i] = TagKey.create(Registries.BIOME, LizardCore.id("base_stone/" + NAMES[i]));
        return t;
    }

    private static ResourceKey<Biome> cave(String name) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("terralith", "cave/" + name));
    }

    private static int[][] offsets() {
        int[][] o = new int[17][];
        o[0] = new int[]{0, 0};
        int i = 1;
        for (int r : new int[]{R1, R2}) {
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;

                int s = dx != 0 && dz != 0 ? r * 7 / 10 : r;
                o[i++] = new int[]{dx * s, dz * s};
            }
        }
        return o;
    }

    private static BlockState[] states() {
        BlockState[] s = states;
        if (s == null) {
            s = new BlockState[]{Blocks.CALCITE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(), Blocks.RED_SANDSTONE.defaultBlockState(),
                    Blocks.TUFF.defaultBlockState(),
                    BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("create", "limestone")).orElse(Blocks.STONE).defaultBlockState(),
                    Blocks.GRANITE.defaultBlockState(), Blocks.DIORITE.defaultBlockState(), Blocks.ANDESITE.defaultBlockState()};
            states = s;
        }
        return s;
    }

    public static Climate.Sampler surfaceSampler(Climate.Sampler s) {
        synchronized (SURFACE_SAMPLERS) {
            return SURFACE_SAMPLERS.computeIfAbsent(s, k -> new Climate.Sampler(k.temperature(), k.humidity(), k.continentalness(),
                    k.erosion(), DensityFunctions.zero(), k.weirdness(), k.spawnTarget()));
        }
    }

    public static BiomeResolver withoutRemovedCaves(BiomeResolver resolver) {
        return (x, y, z, sampler) -> {
            Holder<Biome> b = resolver.getNoiseBiome(x, y, z, sampler);
            return b.unwrapKey().filter(REMOVED_CAVES::contains).isPresent() ? resolver.getNoiseBiome(x, y, z, surfaceSampler(sampler)) : b;
        };
    }

    public static SurfaceRules.RuleSource rule(BiomeSource source) {
        Cache c;
        synchronized (CACHES) {
            c = CACHES.computeIfAbsent(source, Cache::new);
        }
        return new Rule(c);
    }

    private static final class Cache {
        private final BiomeSource source;
        private final Long2ByteMap stones = new Long2ByteOpenHashMap();
        private final Long2ByteMap decisions = new Long2ByteOpenHashMap();

        Cache(BiomeSource source) { this.source = source; }

        byte stone(int qx, int qz, Climate.Sampler sampler) {
            long k = (long) qx << 32 | (qz & 0xffffffffL);
            synchronized (stones) {
                if (stones.containsKey(k)) return stones.get(k);
            }
            Holder<Biome> b = source.getNoiseBiome(qx, 0, qz, surfaceSampler(sampler));
            byte r = -1;
            for (byte i = 0; i < TAGS.length; i++) if (b.is(TAGS[i])) { r = i; break; }
            synchronized (stones) {
                if (stones.size() > 400_000) stones.clear();
                stones.put(k, r);
            }
            return r;
        }

        byte decision(int qx, int qz, Climate.Sampler sampler) {
            long k = (long) qx << 32 | (qz & 0xffffffffL);
            synchronized (decisions) {
                if (decisions.containsKey(k)) return decisions.get(k);
            }
            int[] votes = new int[TAGS.length + 1];
            for (int[] o : OFFSETS) votes[stone(qx + o[0], qz + o[1], sampler) + 1]++;
            byte r = -1;
            for (int i = 1; i < votes.length; i++) if (votes[i] >= NEED) { r = (byte) (i - 1); break; }
            synchronized (decisions) {
                if (decisions.size() > 400_000) decisions.clear();
                decisions.put(k, r);
            }
            return r;
        }
    }

    private record Rule(Cache cache) implements SurfaceRules.RuleSource {
        @Override
        public KeyDispatchDataCodec<? extends SurfaceRules.RuleSource> codec() {
            return KeyDispatchDataCodec.of(MapCodec.unit(this));
        }

        @Override
        public SurfaceRules.SurfaceRule apply(SurfaceRules.Context ctx) {
            BlockState[] s = states();
            Climate.Sampler sampler = ctx.randomState.sampler();
            SurfaceRules.Condition above = ctx.abovePreliminarySurface;
            return new SurfaceRules.SurfaceRule() {
                int lx = Integer.MIN_VALUE, lz;
                BlockState last;

                @Override
                public BlockState tryApply(int x, int y, int z) {
                    if (above.test()) return null;
                    if (x != lx || z != lz) {
                        lx = x;
                        lz = z;

                        int h = (x * 73428767) ^ (z * 912931);
                        int jx = (h & 3) - 2, jz = ((h >> 2) & 3) - 2;
                        byte d = cache.decision((x + jx) >> 2, (z + jz) >> 2, sampler);
                        last = d < 0 ? null : s[d];
                    }
                    return last;
                }
            };
        }
    }
}
