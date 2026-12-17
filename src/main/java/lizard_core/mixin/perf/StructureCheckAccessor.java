package lizard_core.mixin.perf;

import it.unimi.dsi.fastutil.longs.Long2BooleanMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.ChunkScanAccess;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheck;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Map;

@Mixin(StructureCheck.class)
public interface StructureCheckAccessor {

    @Accessor("loadedChunks")
    Long2ObjectMap<Object2IntMap<Structure>> lizard_core$loadedChunks();

    @Accessor("featureChecks")
    Map<Structure, Long2BooleanMap> lizard_core$featureChecks();

    @Accessor("seed")
    long lizard_core$seed();

    @Accessor("storageAccess")
    ChunkScanAccess lizard_core$storageAccess();

    @Invoker("canCreateStructure")
    boolean lizard_core$canCreateStructure(ChunkPos chunkPos, Structure structure);
}
