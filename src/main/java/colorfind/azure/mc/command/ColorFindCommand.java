package colorfind.azure.mc.command;

import colorfind.azure.mc.game.RoundState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

import java.util.function.Supplier;

public class ColorFindCommand{
    private static RoundState currentState = RoundState.IDLE;

    public static void register(){
        CommandRegistrationCallback.EVENT.register(ColorFindCommand::registerCommands);
    }

    private static void registerCommands(
        CommandDispatcher<ServerCommandSource> dispatcher,
        CommandRegistryAccess registryAccess,
        CommandManager.RegistrationEnvironment environment
    ) {
        // Command start game : /colorfind start <rounds>
        dispatcher.register(
            CommandManager.literal("colorfind")
                .then(CommandManager.literal("start"))  
                    .then(CommandManager.argument("rounds", IntegerArgumentType.integer(1, 20)))
                        .executes(ctx -> {
                            int rounds = IntegerArgumentType.getInteger(ctx, "rounds");
                            ServerCommandSource source = ctx.getSource();

                            if (currentState != RoundState.IDLE && currentState != RoundState.FINISHED) {
                                source.sendFeedback(
                                    (Supplier<Text>) () -> Text.literal("The game is still ongoing!"),
                                    false
                                );
                                return 0;
                            }

                            currentState = RoundState.SPINNING;
                            source.sendFeedback(
                                (Supplier<Text>) () -> Text.literal("Color Find start for " + rounds + " rounds."),
                            );
                            return 1;
                        })  
        )
    }
}