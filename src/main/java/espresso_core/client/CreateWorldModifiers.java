package espresso_core.client;

import espresso_core.modifier.WorldModifiers;
import espresso_core.modifier.WorldModifiers.Choice;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

public final class CreateWorldModifiers {
    private static Choice current = Choice.DEFAULT;
    private static CycleButton<WorldCreationUiState.SelectedGameMode> gameModeButton;

    private CreateWorldModifiers() {}

    public static void setGameModeButton(CycleButton<WorldCreationUiState.SelectedGameMode> button) {
        gameModeButton = button;
    }

    public static List<LayoutElement> buildButtons(WorldCreationUiState ui) {
        current = Choice.DEFAULT;
        ui.setDifficulty(current.difficulty().vanilla);
        ui.addListener(s -> {
            if (gameModeButton != null) gameModeButton.active = !s.isDebug() && current.difficulty() != WorldModifiers.Difficulty.HARDCORE;
        });
        return List.of(
                button("automation", WorldModifiers.Automation.values(), current.automation(),
                        v -> current = new Choice(v, current.villages(), current.difficulty())),
                button("villages", WorldModifiers.Villages.values(), current.villages(),
                        v -> current = new Choice(current.automation(), v, current.difficulty())),
                button("difficulty", WorldModifiers.Difficulty.values(), current.difficulty(), v -> {
                    current = new Choice(current.automation(), current.villages(), v);
                    if (v == WorldModifiers.Difficulty.HARDCORE) ui.setGameMode(WorldCreationUiState.SelectedGameMode.SURVIVAL);
                    ui.setDifficulty(v.vanilla);
                }));
    }

    private static <T extends WorldModifiers.Option> CycleButton<T> button(String category, T[] values, T initial, Consumer<T> onChange) {
        return CycleButton.<T>builder(WorldModifiers.Option::displayName)
                .withValues(values)
                .withInitialValue(initial)
                .withTooltip(v -> Tooltip.create(v.info()))
                .create(0, 0, 210, 20, Component.translatable("espresso_core.modifier." + category), (b, v) -> onChange.accept(v));
    }

    // called right before the world is created
    public static void apply(WorldCreationUiState ui) {
        if (current.difficulty() == WorldModifiers.Difficulty.HARDCORE && ui.getGameMode() == WorldCreationUiState.SelectedGameMode.SURVIVAL) {
            ui.setGameMode(WorldCreationUiState.SelectedGameMode.HARDCORE);
        }
        WorldModifiers.setPending(current);
    }
}
