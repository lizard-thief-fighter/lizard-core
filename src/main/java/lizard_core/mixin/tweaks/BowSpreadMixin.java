package lizard_core.mixin.tweaks;

import lizard_core.mobs.MobTweaks;
import net.minecraft.world.item.BowItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BowItem.class)
public abstract class BowSpreadMixin {
    private static final String SHOOT = "Lnet/minecraft/world/item/BowItem;shoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;Ljava/util/List;FFZLnet/minecraft/world/entity/LivingEntity;)V";

    @ModifyArg(method = "releaseUsing", at = @At(value = "INVOKE", target = SHOOT), index = 6)
    private float lizard_core$spread(float spread) {
        MobTweaks.BowShot shot = MobTweaks.BOW_SHOT.get();
        return shot == null ? spread : shot.spread();
    }

    @ModifyArg(method = "releaseUsing", at = @At(value = "INVOKE", target = SHOOT), index = 7)
    private boolean lizard_core$crit(boolean crit) {
        MobTweaks.BowShot shot = MobTweaks.BOW_SHOT.get();
        return shot == null ? crit : shot.crit();
    }

    @Inject(method = "releaseUsing", at = @At("RETURN"))
    private void lizard_core$clear(CallbackInfo ci) {
        MobTweaks.BOW_SHOT.remove();
    }
}
