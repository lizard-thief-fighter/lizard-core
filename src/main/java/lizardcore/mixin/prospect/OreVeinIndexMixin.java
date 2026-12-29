package lizardcore.mixin.prospect;

import java.lang.reflect.Method;
import java.util.Optional;
import lizardcore.prospect.Prospecting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.farcr.nomansland.common.world.orevein.OreVeinSystem", remap = false)
public abstract class OreVeinIndexMixin {
    @Unique
    private static final ThreadLocal<ServerLevel> lizardcore$level = new ThreadLocal<>();
    @Unique
    private static Method lizardcore$type, lizardcore$x, lizardcore$z, lizardcore$minY, lizardcore$maxY;

    @Inject(method = "buildVeins", at = @At("HEAD"), require = 0)
    private void lizardcore$begin(WorldGenRegion region, net.minecraft.world.level.chunk.ChunkAccess chunk, net.minecraft.world.level.levelgen.WorldGenerationContext context,
                                   net.minecraft.world.level.levelgen.RandomState random, net.minecraft.world.level.block.state.BlockState state, CallbackInfo ci) {
        lizardcore$level.set(region.getLevel());
    }

    @Inject(method = "buildVeins", at = @At("RETURN"), require = 0)
    private void lizardcore$end(WorldGenRegion region, net.minecraft.world.level.chunk.ChunkAccess chunk, net.minecraft.world.level.levelgen.WorldGenerationContext context,
                                 net.minecraft.world.level.levelgen.RandomState random, net.minecraft.world.level.block.state.BlockState state, CallbackInfo ci) {
        lizardcore$level.remove();
    }

    @Inject(method = "createOreVein", at = @At("RETURN"), require = 0)
    private void lizardcore$record(CallbackInfoReturnable<Optional<?>> cir) {
        ServerLevel level = lizardcore$level.get();
        Optional<?> result = cir.getReturnValue();
        if (level == null || result == null || result.isEmpty()) return;
        Object vein = result.get();
        try {
            if (lizardcore$type == null) {
                Class<?> c = vein.getClass();
                lizardcore$type = c.getMethod("type");
                lizardcore$x = c.getMethod("x");
                lizardcore$z = c.getMethod("z");
                lizardcore$minY = c.getMethod("minY");
                lizardcore$maxY = c.getMethod("maxY");
            }
            int y = ((int) lizardcore$minY.invoke(vein) + (int) lizardcore$maxY.invoke(vein)) / 2;
            Prospecting.recordVein(level, lizardcore$type.invoke(vein), (int) lizardcore$x.invoke(vein), y, (int) lizardcore$z.invoke(vein));
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
