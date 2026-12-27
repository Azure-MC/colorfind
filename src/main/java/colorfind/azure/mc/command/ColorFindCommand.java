package colorfind.azure.mc.command;

import colorfind.azure.mc.config.ColorFindConfig;
import colorfind.azure.mc.config.Lang;
import colorfind.azure.mc.game.GameManager;
import colorfind.azure.mc.game.ui.TotalWinsSidebar;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.BooleanArgument;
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

        private static int startMatch(CommandSourceStack source, int rounds) {
                if (!GameManager.startGame(source.getServer(), rounds)) {
                        source.sendSuccess(
                                () -> Component.literal(Lang.tr("game.already_running")),
                                false);
                        return 0;
                }

                source.sendSuccess(
                        () -> Component.literal(Lang.tr("game.started", rounds)),
                        false);
                return Command.SINGLE_SUCCESS;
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
                                        src.sendSystemMessage(Component.literal(Lang.tr("info.text")));
                                        return Command.SINGLE_SUCCESS;
                                }))
                        // Command start game : /colorfind start or /colorfind start [rounds]
                        .then(Commands.literal("start")
                                .executes(ctx -> startMatch(ctx.getSource(), ColorFindConfig.defaultRounds))
                                .then(Commands.argument("rounds", IntegerArgument.integer(1, 50))
                                        .executes(ctx -> startMatch(
                                                ctx.getSource(),
                                                IntegerArgument.getInteger(ctx, "rounds")
                                        ))))
                        // Command stop game : /colorfind stop
                        .then(Commands.literal("stop")
                                .executes(ctx -> {
                                    CommandSourceStack source = ctx.getSource();

                                    if (!GameManager.stopGame(source.getServer())) {
                                        source.sendSuccess(
                                                () -> Component.literal(Lang.tr("game.not_running")),
                                                false);
                                        return 0;
                                    }

                                    source.sendSuccess(
                                            () -> Component.literal(Lang.tr("game.stopped")),
                                            false);
                                    return 1;
                                }))
                        // Command change lang : /colorfind lang <en|id>
                        .then(Commands.literal("lang")
                                .then(Commands.literal("en").executes(ctx -> {
                                        ColorFindConfig.language = "en";
                                        ColorFindConfig.save();
                                        ctx.getSource().sendSystemMessage(Component.literal(Lang.tr("lang.updated", "English (en)")));
                                        return Command.SINGLE_SUCCESS;
                                }))
                                .then(Commands.literal("id").executes(ctx -> {
                                        ColorFindConfig.language = "id";
                                        ColorFindConfig.save();
                                        ctx.getSource().sendSystemMessage(Component.literal(Lang.tr("lang.updated", "Bahasa Indonesia (id)")));
                                        return Command.SINGLE_SUCCESS;
                                })))
                        // Command mod configuration : /colorfind config
                        .then(Commands.literal("config")
                                .executes(ctx -> {
                                        ctx.getSource().sendSystemMessage(Component.literal(
                                                Lang.tr(
                                                        "config.header",
                                                        ColorFindConfig.sidebar,
                                                        ColorFindConfig.firework,
                                                        ColorFindConfig.clearInventory,
                                                        ColorFindConfig.starterKit,
                                                        ColorFindConfig.defaultRounds,
                                                        ColorFindConfig.language,
                                                        ColorFindConfig.noRepeatItems
                                                )
                                        ));
                                        return Command.SINGLE_SUCCESS;
                                })                        
                                // Command show config help : /colorfind config help
                                .then(Commands.literal("help")
                                        .executes(ctx -> {
                                                ctx.getSource().sendSystemMessage(Component.literal(
                                                        Lang.tr("config.help")
                                                ));
                                                return Command.SINGLE_SUCCESS;
                                        }))
                                // Command show sidebar : /colorfind config sidebar <value>
                                .then(Commands.literal("sidebar")
                                        .then(Commands.argument("value", BooleanArgument.bool()).executes(ctx -> {
                                                ColorFindConfig.sidebar = BooleanArgument.getBool(ctx, "value");
                                                ColorFindConfig.save();
                                                TotalWinsSidebar.refresh(ctx.getSource().getServer());
                                                ctx.getSource().sendSystemMessage(Component.literal(
                                                        Lang.tr("config.updated", "sidebar", ColorFindConfig.sidebar)));
                                                return Command.SINGLE_SUCCESS;
                                        }))
                                )
                                // Command show firework : /colorfind config firework <value>
                                .then(Commands.literal("firework")
                                        .then(Commands.argument("value", BooleanArgument.bool()).executes(ctx -> {
                                                ColorFindConfig.firework = BooleanArgument.getBool(ctx, "value");
                                                ColorFindConfig.save();
                                                ctx.getSource().sendSystemMessage(Component.literal(Lang.tr("config.updated", "firework", ColorFindConfig.firework)));
                                                return Command.SINGLE_SUCCESS;
                                        }))
                                )
                                // Command clear inventory : /colorfind config clearInventory <value>
                                .then(Commands.literal("clearInventory")
                                        .then(Commands.argument("value", BooleanArgument.bool()).executes(ctx -> {
                                                ColorFindConfig.clearInventory = BooleanArgument.getBool(ctx, "value");
                                                ColorFindConfig.save();
                                                ctx.getSource().sendSystemMessage(Component.literal(Lang.tr("config.updated", "clearInventory", ColorFindConfig.clearInventory)));
                                                return Command.SINGLE_SUCCESS;
                                        }))
                                )
                                // Command starter kit : /colorfind config starterKit <value>
                                .then(Commands.literal("starterKit")
                                        .then(Commands.argument("value", BooleanArgument.bool()).executes(ctx -> {
                                                ColorFindConfig.starterKit = BooleanArgument.getBool(ctx, "value");
                                                ColorFindConfig.save();
                                                ctx.getSource().sendSystemMessage(Component.literal(Lang.tr("config.updated", "starterKit", ColorFindConfig.starterKit)));
                                                return Command.SINGLE_SUCCESS;
                                        }))
                                )
                                // Command set default rounds : /colorfind config defaultRounds <value>
                                .then(Commands.literal("defaultRounds")
                                        .then(Commands.argument("value", IntegerArgument.integer(1, 50)).executes(ctx -> {
                                                ColorFindConfig.defaultRounds = IntegerArgument.getInteger(ctx, "value");
                                                ColorFindConfig.save();
                                                ctx.getSource().sendSystemMessage(Component.literal(Lang.tr("config.updated", "defaultRounds", ColorFindConfig.defaultRounds)));
                                                return Command.SINGLE_SUCCESS;
                                        }))
                                )
                                // Command exclusive item : /colorfind config noRepeatItems <value>
                                .then(Commands.literal("noRepeatItems")
                                        .then(Commands.argument("value", BooleanArgument.bool()).executes(ctx -> {
                                                ColorFindConfig.noRepeatItems = BooleanArgument.getBool(ctx, "value");
                                                ColorFindConfig.save();
                                                ctx.getSource().sendSystemMessage(Component.literal(
                                                        Lang.tr("config.updated", "noRepeatItems", ColorFindConfig.noRepeatItems)));
                                                return Command.SINGLE_SUCCESS;
                                        }))
                                )
                        )
                );
    }
}