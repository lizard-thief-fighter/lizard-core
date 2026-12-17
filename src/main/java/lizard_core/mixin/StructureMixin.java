package lizard_core.mixin;

import lizard_core.modifier.VillageRules;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(Structure.class)
public abstract class StructureMixin {
    @Inject(method = "generate", at = @At("HEAD"), cancellable = true)
    private void lizard_core$villages(RegistryAccess registries, ChunkGenerator generator, BiomeSource biomes, RandomState random,
                                        StructureTemplateManager templates, long seed, ChunkPos pos, int references,
                                        LevelHeightAccessor height, Predicate<Holder<Biome>> biomeCheck,
                                        CallbackInfoReturnable<StructureStart> cir) {
        Holder<Structure> self = registries.registryOrThrow(Registries.STRUCTURE).wrapAsHolder((Structure) (Object) this);
        if (!VillageRules.allowStructure(self, seed, pos.x, pos.z)) cir.setReturnValue(StructureStart.INVALID_START);
    }
}
