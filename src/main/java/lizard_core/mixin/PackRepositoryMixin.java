package lizard_core.mixin;

import com.google.common.collect.ImmutableList;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mixin(PackRepository.class)
public class PackRepositoryMixin {
    private static final String PREFIX = "mod/lizard_core:datapacks/";

    @Inject(method = "rebuildSelected", at = @At("RETURN"), cancellable = true)
    private void lizard_core$ownPacksOnTop(Collection<String> ids, CallbackInfoReturnable<List<Pack>> cir) {
        List<Pack> rest = new ArrayList<>();
        List<Pack> ours = new ArrayList<>();
        for (Pack p : cir.getReturnValue()) (p.getId().startsWith(PREFIX) ? ours : rest).add(p);
        if (ours.isEmpty()) return;
        rest.addAll(ours);
        cir.setReturnValue(ImmutableList.copyOf(rest));
    }
}
