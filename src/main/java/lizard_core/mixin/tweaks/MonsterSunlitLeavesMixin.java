package lizard_core.mixin.tweaks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import lizard_core.tweaks.SunlitLeaves;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Monster.class)
public abstract class MonsterSunlitLeavesMixin {
    @ModifyReturnValue(method = "isDarkEnoughToSpawn", at = @At("RETURN"))
    private static boolean lizard_core$sunlitLeaves(boolean original, ServerLevelAccessor level, BlockPos pos, RandomSource random) {
        if (!original || !SunlitLeaves.underCanopy(level, pos)) return original;
        return SunlitLeaves.darkEnoughInOpen(level, random);
    }
}
