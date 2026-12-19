package lizard_core.mixin.prospect;

import java.lang.reflect.Method;
import java.util.Optional;
import lizard_core.prospect.Prospecting;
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
    private static final ThreadLocal<ServerLevel> lizard_core$level = new ThreadLocal<>();
    @Unique
    private static Method lizard_core$type, lizard_core$x, lizard_core$z, lizard_core$minY, lizard_core$maxY;

    @Inject(method = "buildVeins", at = @At("HEAD"), require = 0)
    private void lizard_core$begin(WorldGenRegion region, net.minecraft.world.level.chunk.ChunkAccess chunk, net.minecraft.world.level.levelgen.WorldGenerationContext context,
                                   net.minecraft.world.level.levelgen.RandomState random, net.minecraft.world.level.block.state.BlockState state, CallbackInfo ci) {
        lizard_core$level.set(region.getLevel());
    }

    @Inject(method = "buildVeins", at = @At("RETURN"), require = 0)
    private void lizard_core$end(WorldGenRegion region, net.minecraft.world.level.chunk.ChunkAccess chunk, net.minecraft.world.level.levelgen.WorldGenerationContext context,
                                 net.minecraft.world.level.levelgen.RandomState random, net.minecraft.world.level.block.state.BlockState state, CallbackInfo ci) {
        lizard_core$level.remove();
    }

    @Inject(method = "createOreVein", at = @At("RETURN"), require = 0)
    private void lizard_core$record(CallbackInfoReturnable<Optional<?>> cir) {
        ServerLevel level = lizard_core$level.get();
        Optional<?> result = cir.getReturnValue();
        if (level == null || result == null || result.isEmpty()) return;
        Object vein = result.get();
        try {
            if (lizard_core$type == null) {
                Class<?> c = vein.getClass();
                lizard_core$type = c.getMethod("type");
                lizard_core$x = c.getMethod("x");
                lizard_core$z = c.getMethod("z");
                lizard_core$minY = c.getMethod("minY");
                lizard_core$maxY = c.getMethod("maxY");
            }
            int y = ((int) lizard_core$minY.invoke(vein) + (int) lizard_core$maxY.invoke(vein)) / 2;
            Prospecting.recordVein(level, lizard_core$type.invoke(vein), (int) lizard_core$x.invoke(vein), y, (int) lizard_core$z.invoke(vein));
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
