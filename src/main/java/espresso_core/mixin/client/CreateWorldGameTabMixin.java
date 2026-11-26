package espresso_core.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import espresso_core.client.CreateWorldModifiers;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Arrays;

@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$GameTab")
public abstract class CreateWorldGameTabMixin {
    private static final String ADD_CHILD = "Lnet/minecraft/client/gui/layouts/GridLayout$RowHelper;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;Lnet/minecraft/client/gui/layouts/LayoutSettings;)Lnet/minecraft/client/gui/layouts/LayoutElement;";

    // hardcore is picked through difficulty instead
    @ModifyArg(method = "<init>", index = 0, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/components/CycleButton$Builder;withValues([Ljava/lang/Object;)Lnet/minecraft/client/gui/components/CycleButton$Builder;"))
    private Object[] espresso_core$dropHardcore(Object[] values) {
        return Arrays.stream(values).filter(v -> v != WorldCreationUiState.SelectedGameMode.HARDCORE).toArray();
    }

    @SuppressWarnings("unchecked")
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = ADD_CHILD, ordinal = 1))
    private LayoutElement espresso_core$grabGameMode(GridLayout.RowHelper helper, LayoutElement child, LayoutSettings settings, Operation<LayoutElement> original) {
        CreateWorldModifiers.setGameModeButton((CycleButton<WorldCreationUiState.SelectedGameMode>) child);
        return original.call(helper, child, settings);
    }

    // swap vanilla difficulty for the three modifier buttons; vanilla's button is kept but never laid out
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = ADD_CHILD, ordinal = 2))
    private LayoutElement espresso_core$replaceDifficulty(GridLayout.RowHelper helper, LayoutElement child, LayoutSettings settings,
                                                          Operation<LayoutElement> original, @Local(argsOnly = true) CreateWorldScreen screen) {
        for (LayoutElement button : CreateWorldModifiers.buildButtons(screen.getUiState())) {
            original.call(helper, button, settings);
        }
        return child;
    }
}
