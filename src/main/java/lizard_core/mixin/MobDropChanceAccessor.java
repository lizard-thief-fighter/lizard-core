package lizard_core.mixin;

import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Mob.class)
public interface MobDropChanceAccessor {
    @Accessor("handDropChances")
    float[] lizard_core$handDropChances();
}
