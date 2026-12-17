package lizard_core.mixin.tweaks;

import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Set;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerAdvancementManager.class)
public class NoAdvancementsMixin {
    @Unique
    private static final Set<String> lizard_core$KEPT_NAMESPACES = Set.of("espresso", "lizard_core");

    @WrapOperation(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableMap$Builder;buildOrThrow()Lcom/google/common/collect/ImmutableMap;"))
    private ImmutableMap<ResourceLocation, AdvancementHolder> lizard_core$onlyOurs(ImmutableMap.Builder<ResourceLocation, AdvancementHolder> builder, Operation<ImmutableMap<ResourceLocation, AdvancementHolder>> original) {
        ImmutableMap<ResourceLocation, AdvancementHolder> advancements = original.call(builder);
        ImmutableMap.Builder<ResourceLocation, AdvancementHolder> kept = ImmutableMap.builder();
        advancements.forEach((id, holder) -> {
            if (lizard_core$KEPT_NAMESPACES.contains(id.getNamespace())) kept.put(id, holder);
        });
        return kept.buildOrThrow();
    }
}
