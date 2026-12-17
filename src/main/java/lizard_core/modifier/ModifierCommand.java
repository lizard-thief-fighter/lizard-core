package lizard_core.modifier;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class ModifierCommand {
    private ModifierCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> automation = Commands.literal("automation");
        for (WorldModifiers.Automation a : WorldModifiers.Automation.values()) {
            automation.then(Commands.literal(a.id()).executes(ctx -> {
                WorldModifiers.get(ctx.getSource().getServer()).setAutomation(a);
                return changed(ctx.getSource(), a);
            }));
        }
        LiteralArgumentBuilder<CommandSourceStack> villages = Commands.literal("villages");
        for (WorldModifiers.Villages v : WorldModifiers.Villages.values()) {
            villages.then(Commands.literal(v.id()).executes(ctx -> {
                WorldModifiers.get(ctx.getSource().getServer()).setVillages(ctx.getSource().getServer(), v);
                return changed(ctx.getSource(), v);
            }));
        }
        LiteralArgumentBuilder<CommandSourceStack> difficulty = Commands.literal("difficulty");
        for (WorldModifiers.Difficulty d : new WorldModifiers.Difficulty[]{WorldModifiers.Difficulty.PEACEFUL, WorldModifiers.Difficulty.NORMAL}) {
            difficulty.then(Commands.literal(d.id()).executes(ctx -> {
                WorldModifiers m = WorldModifiers.get(ctx.getSource().getServer());
                if (m.difficulty() == WorldModifiers.Difficulty.HARDCORE) {
                    ctx.getSource().sendFailure(Component.translatable("lizard_core.command.modifiers.hardcore"));
                    return 0;
                }
                m.setDifficulty(ctx.getSource().getServer(), d);
                return changed(ctx.getSource(), d);
            }));
        }
        dispatcher.register(Commands.literal("espresso").then(Commands.literal("modifiers")
                .executes(ctx -> {
                    WorldModifiers m = WorldModifiers.get(ctx.getSource().getServer());
                    ctx.getSource().sendSuccess(() -> Component.translatable("lizard_core.command.modifiers.list",
                            m.automation().displayName(), m.villages().displayName(), m.difficulty().displayName()), false);
                    return 1;
                })
                .then(Commands.literal("set").requires(s -> s.hasPermission(2))
                        .then(automation).then(villages).then(difficulty))));
    }

    private static int changed(CommandSourceStack source, WorldModifiers.Option o) {
        source.sendSuccess(() -> Component.translatable("lizard_core.command.modifiers.set",
                Component.translatable("lizard_core.modifier." + o.category()), o.displayName()), true);
        return 1;
    }
}
