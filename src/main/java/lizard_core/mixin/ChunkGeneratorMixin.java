package lizard_core.mixin;

import lizard_core.modifier.VillageRules;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
    @ModifyVariable(method = "findNearestMapStructure", at = @At("HEAD"), argsOnly = true)
    private HolderSet<Structure> lizard_core$skipBlocked(HolderSet<Structure> structures) {
        if (structures.stream().noneMatch(VillageRules::blocked)) return structures;
        return HolderSet.direct(structures.stream().filter(h -> !VillageRules.blocked(h)).toList());
    }
}
