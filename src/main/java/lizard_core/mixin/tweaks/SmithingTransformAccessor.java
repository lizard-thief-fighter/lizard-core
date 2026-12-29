package lizard_core.mixin.tweaks;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SmithingTransformRecipe.class)
public interface SmithingTransformAccessor {
    @Accessor("template")
    Ingredient lizard_core$template();

    @Accessor("base")
    Ingredient lizard_core$base();

    @Accessor("addition")
    Ingredient lizard_core$addition();
}
