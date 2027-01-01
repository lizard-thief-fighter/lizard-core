package lizardcore.tweaks;

import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import lizardcore.Features;
import lizardcore.LizardCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class PortalCompass {
    private static final int INTERVAL = 20;
    private static final int RADIUS = 256;

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LizardCore.MOD_ID);
    public static final Supplier<AttachmentType<Optional<GlobalPos>>> TARGET = ATTACHMENTS.register("compass_target", () -> AttachmentType.builder(() -> Optional.<GlobalPos>empty())
            .sync((holder, to) -> holder == to, ByteBufCodecs.optional(GlobalPos.STREAM_CODEC)).build());

    private static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, LizardCore.MOD_ID);
    private static final DeferredHolder<PoiType, PoiType> END_GATEWAY = POI_TYPES.register("end_gateway",
            () -> new PoiType(Set.copyOf(Blocks.END_GATEWAY.getStateDefinition().getPossibleStates()), 0, 1));

    private PortalCompass() {}

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        POI_TYPES.register(modBus);
        if (Features.on("portal_compasses")) NeoForge.EVENT_BUS.addListener(PortalCompass::onPlayerTick);
    }

    private static ResourceKey<PoiType> tracked(ResourceKey<Level> dimension) {
        if (dimension == Level.NETHER) return PoiTypes.NETHER_PORTAL;
        if (dimension == Level.END) return END_GATEWAY.getKey();
        return null;
    }

    private static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer player) || player.tickCount % INTERVAL != 0) return;
        Optional<GlobalPos> target = target(player.serverLevel(), player.blockPosition());
        if (!target.equals(player.getData(TARGET))) player.setData(TARGET, target);
    }

    public static Optional<GlobalPos> target(ServerLevel level, BlockPos from) {
        ResourceKey<PoiType> type = tracked(level.dimension());
        if (type == null) return Optional.empty();
        return level.getPoiManager().findClosest(poi -> poi.is(type), from, RADIUS, PoiManager.Occupancy.ANY)
                .map(pos -> GlobalPos.of(level.dimension(), pos));
    }
}
