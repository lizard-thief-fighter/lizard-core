package lizard_core.mixin.tweaks;

import lizard_core.tweaks.Recycling;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ReloadableServerResources.class, priority = 2000)
public abstract class RecyclingMixin {
    @Shadow
    public abstract RecipeManager getRecipeManager();

    @Inject(method = "updateRegistryTags()V", at = @At("RETURN"))
    private void lizard_core$recycling(CallbackInfo ci) {
        Recycling.generate(getRecipeManager(), RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY));
    }
}
