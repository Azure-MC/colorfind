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
        // Command start game : /colorfind start <rounds>
        dispatcher.register(
                Commands.literal("colorfind")
                        .then(Commands.literal("start")
                                .then(Commands.argument("rounds", IntegerArgument.integer(1, 20))
                                        .executes(ctx -> {
                                            int rounds = IntegerArgument.getInteger(ctx, "rounds");
                                            CommandSourceStack source = ctx.getSource();

                                            if (!GameManager.startGame(source.getServer(), rounds)) {
                                                source.sendSuccess(
                                                        () -> Component.literal("The game is still ongoing!"),
                                                        false);
                                                return 0;
                                            }

                                            source.sendSuccess(
                                                    () -> Component
                                                            .literal("Color Find start for " + rounds + " rounds."),
                                                    false);
                                            return 1;
                                        }))));
    }
}
