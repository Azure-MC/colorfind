package colorfind.azure.mc.command;

import colorfind.azure.mc.game.GameManager;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.IntegerArgument;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class ColorFindCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register(ColorFindCommand::registerCommands);
    }

    private static void registerCommands(
            CommandDispatcher<CommandSourceStack> dispatcher,
            CommandBuildContext registryAccess,
            Commands.CommandSelection environment) {
        dispatcher.register(
                Commands.literal("colorfind")
                        // Command start game : /colorfind start <rounds>
                        .then(Commands.literal("start")
                                .then(Commands.argument("rounds", IntegerArgument.integer(1, 20))
                                        .executes(ctx -> {
                                            int rounds = IntegerArgument.getInteger(ctx, "rounds");
                                            CommandSourceStack source = ctx.getSource();

                                            if (!GameManager.startGame(source.getServer(), rounds)) {
                                                source.sendSuccess(
                                                        () -> Component.literal("§c[ColorFind] §fThe game is still ongoing! Use /colorfind stop first."),
                                                        false);
                                                return 0;
                                            }

                                            source.sendSuccess(
                                                    () -> Component.literal("§c[ColorFind] §fGame start for " + rounds + " rounds."),
                                                    false);
                                            return 1;
                                        })))
                        // Command stop game : /colorfind stop
                        .then(Commands.literal("stop")
                                .executes(ctx -> {
                                    CommandSourceStack source = ctx.getSource();

                                    if (!GameManager.stopGame(source.getServer())) {
                                        source.sendSuccess(
                                                () -> Component.literal("§c[ColorFind] §fNo game is currently running."),
                                                false);
                                        return 0;
                                    }

                                    source.sendSuccess(
                                            () -> Component.literal("§c[ColorFind] §fGame stopped. You can run /colorfind start <rounds> again."),
                                            false);
                                    return 1;
                                })));
    }
}