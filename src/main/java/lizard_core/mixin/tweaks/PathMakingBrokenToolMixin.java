package lizard_core.mixin.tweaks;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import lizard_core.tweaks.BrokenItems;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.farcr.nomansland.common.event.PathMakingEvents", remap = false)
public class PathMakingBrokenToolMixin {
    @WrapMethod(method = "canContinue", require = 0)
    private static boolean lizard_core$brokenToolNoPaths(PlayerInteractEvent.RightClickBlock event, Operation<Boolean> original) {
        return !BrokenItems.isBroken(event.getItemStack()) && original.call(event);
    }
}
