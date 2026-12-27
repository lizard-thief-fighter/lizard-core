package lizard_core.tweaks;

import java.util.Optional;
import java.util.function.Supplier;
import lizard_core.Features;
import lizard_core.LizardCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class PortalCompass {
    private static final int INTERVAL = 10;

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LizardCore.MOD_ID);
    public static final Supplier<AttachmentType<Optional<GlobalPos>>> TARGET = ATTACHMENTS.register("compass_target", () -> AttachmentType.builder(() -> Optional.<GlobalPos>empty())
            .sync((holder, to) -> holder == to, ByteBufCodecs.optional(GlobalPos.STREAM_CODEC)).build());

    private PortalCompass() {}

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        if (!Features.on("portal_compasses")) return;
        NeoForge.EVENT_BUS.addListener(PortalCompass::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(PortalCompass::onPlayerTick);
    }

    private static Block tracked(ResourceKey<Level> dimension) {
        if (dimension == Level.NETHER) return Blocks.NETHER_PORTAL;
        if (dimension == Level.END) return Blocks.END_GATEWAY;
        return null;
    }

    public static void onBlockChange(ServerLevel level, BlockPos pos, BlockState before, BlockState after) {
        Block block = tracked(level.dimension());
        if (block == null || before.is(block) == after.is(block)) return;
        BlockPos at = pos.immutable();
        boolean added = after.is(block);
        level.getServer().execute(() -> {
            if (added) PortalIndex.get(level).add(at);
            else PortalIndex.get(level).remove(at);
        });
    }

    private static void onChunkLoad(ChunkEvent.Load e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        Block block = tracked(level.dimension());
        if (block != null) PortalIndex.get(level).scan(e.getChunk(), block);
    }

    private static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer player) || player.tickCount % INTERVAL != 0) return;
        Optional<GlobalPos> target = target(player.serverLevel(), player.blockPosition());
        if (!target.equals(player.getData(TARGET))) player.setData(TARGET, target);
    }

    public static Optional<GlobalPos> target(ServerLevel level, BlockPos from) {
        if (tracked(level.dimension()) == null) return Optional.empty();
        return Optional.ofNullable(PortalIndex.get(level).nearest(from)).map(pos -> GlobalPos.of(level.dimension(), pos));
    }
}
