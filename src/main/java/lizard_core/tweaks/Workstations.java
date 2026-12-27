package lizard_core.tweaks;

import com.mojang.logging.LogUtils;
import lizard_core.FeatureConfig;
import lizard_core.Features;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.world.poi.ExtendPoiTypesEvent;
import org.slf4j.Logger;

import java.util.Optional;

public final class Workstations {
    private static final Logger LOGGER = LogUtils.getLogger();

    private Workstations() {}

    public static void register(IEventBus modBus) {
        if (Features.on("workstation_swap")) modBus.addListener(Workstations::extend);
    }

    private static void extend(ExtendPoiTypesEvent event) {
        for (String rule : FeatureConfig.WORKSTATION_RULES.get()) {
            String problem = apply(event, rule);
            if (problem != null) LOGGER.warn("Skipped workstation_swap rule \"{}\": {}", rule, problem);
        }
    }

    private static String apply(ExtendPoiTypesEvent event, String rule) {
        String[] parts = rule.split("\\|", -1);
        if (parts.length != 2) return "expected profession|block";
        ResourceLocation professionId = ResourceLocation.tryParse(parts[0].trim());
        ResourceLocation blockId = ResourceLocation.tryParse(parts[1].trim());
        if (professionId == null || blockId == null) return "invalid id";

        Optional<VillagerProfession> profession = BuiltInRegistries.VILLAGER_PROFESSION.getOptional(professionId);
        if (profession.isEmpty()) return "unknown profession " + professionId;
        Optional<Block> block = BuiltInRegistries.BLOCK.getOptional(blockId);
        if (block.isEmpty()) return "unknown block " + blockId;

        Optional<ResourceKey<PoiType>> jobSite = BuiltInRegistries.POINT_OF_INTEREST_TYPE.holders()
                .filter(h -> profession.get().heldJobSite().test(h))
                .map(Holder.Reference::key)
                .findFirst();
        if (jobSite.isEmpty()) return professionId + " has no workstation";

        Optional<Holder<PoiType>> owner = block.get().getStateDefinition().getPossibleStates().stream()
                .flatMap(s -> PoiTypes.forState(s).stream())
                .findFirst();
        if (owner.isPresent()) return blockId + " is already used by " + owner.get().getRegisteredName();

        event.addBlockToPoi(jobSite.get(), block.get());
        return null;
    }
}
