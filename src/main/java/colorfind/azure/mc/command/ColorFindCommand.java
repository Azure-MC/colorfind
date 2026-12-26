package colorfind.azure.mc.command;

import colorfind.azure.mc.game.GameManager;

import com.mojang.brigadier.Command;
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
                        // Command info game : /colorfind info
                        .then(Commands.literal("info")
                                .executes(ctx -> {
                                        CommandSourceStack src = ctx.getSource();

                                        src.sendSystemMessage(Component.literal(
                                                "§b§l====| ColorFind Info |====\n"
                                                + "§fMC: §e26.4.1 (Fabric)\n\n"
                                                + "§l§fCommands:\n"
                                                + " §f/colorfind start <rounds> §7- Start match \n"
                                                + " §f/colorfind stop §7- Stop match\n"
                                                + " §f/colorfind info §7- Show this info\n"
                                        ));
                                        return Command.SINGLE_SUCCESS;
                                }))
                        // Command start game : /colorfind start <rounds>
                        .then(Commands.literal("start")
                                .then(Commands.argument("rounds", IntegerArgument.integer(1, 20))
                                        .executes(ctx -> {
                                            int rounds = IntegerArgument.getInteger(ctx, "rounds");
                                            CommandSourceStack source = ctx.getSource();

                                            if (!GameManager.startGame(source.getServer(), rounds)) {
                                                source.sendSuccess(
                                                        () -> Component.literal("§e[ColorFind] §fThe game is still ongoing! Use /colorfind stop"),
                                                        false);
                                                return 0;
                                            }

                                            source.sendSuccess(
                                                    () -> Component.literal("§b[ColorFind] §fGame start for " + rounds + " rounds."),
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
                                            () -> Component.literal("§c[ColorFind] §fGame stopped. Use /colorfind start <rounds> to start new game."),
                                            false);
                                    return 1;
                                })));
    }
}