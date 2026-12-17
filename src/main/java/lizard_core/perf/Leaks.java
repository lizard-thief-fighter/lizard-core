package lizard_core.perf;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.nio.file.Path;

public final class Leaks {
    private Leaks() {}

    private static final Logger LOGGER = LogUtils.getLogger();

    public static void register() {
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> {
            ModList mods = ModList.get();
            for (ServerLevel level : e.getServer().getAllLevels()) {
                if (mods.isLoaded("nomansland")) call(level.getChunkSource().getGenerator(),
                    "com.farcr.nomansland.common.extension.ChunkGeneratorExtension", "nomansland$setStructureState",
                    new Class<?>[]{ChunkGeneratorStructureState.class}, (Object) null);

                if (mods.isLoaded("modernfix")) call(level.getChunkSource().getGeneratorState(),
                    "org.embeddedt.modernfix.duck.IChunkGenerator", "mfix$setStrongholdCachePath",
                    new Class<?>[]{Path.class, net.minecraft.server.MinecraftServer.class}, null, null);
            }
        });
    }

    static void call(Object target, String type, String method, Class<?>[] params, Object... args) {
        try {
            Class<?> c = Class.forName(type);
            if (!c.isInstance(target)) return;
            Method m = c.getMethod(method, params);
            m.invoke(target, args);
        } catch (ReflectiveOperationException | LinkageError ex) {
            LOGGER.debug("lizard_core: leak fix {} skipped", method, ex);
        }
    }
}
