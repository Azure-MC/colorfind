package colorfind.azure.mc.game.ui;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.ArrayList;
import java.util.List;

public class TotalWinsSidebar {
    private static final String OBJECTIVE_NAME = "cf_wins";
    private static final String TEAM_PREFIX = "cf_line_";
    private static final int MAX_LINES = 8;

    public static void refresh(MinecraftServer server) {
        if (server == null) return;

        Scoreboard scoreboard = server.getScoreboard();
        Objective existing = scoreboard.getObjective(OBJECTIVE_NAME);
        if (existing != null) {
            scoreboard.removeObjective(existing);
        }

        Objective objective = scoreboard.addObjective(
                OBJECTIVE_NAME,
                ObjectiveCriteria.DUMMY,
                buildTitle(),
                ObjectiveCriteria.RenderType.INTEGER,
                true,
                null
        );
        scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR, objective);

        List<String> lines = buildLines();
        for (int i = 0; i < lines.size(); i++) {
            String holder = uniqueHolder(i);
            String teamName = TEAM_PREFIX + i;

            PlayerTeam team = scoreboard.getPlayerTeam(teamName);
            if (team == null) {
                team = scoreboard.addPlayerTeam(teamName);
            }
            team.setPlayerPrefix(Component.literal(lines.get(i)));
            team.setPlayerSuffix(Component.empty());

            scoreboard.addPlayerToTeam(holder, team);
            scoreboard.getOrCreatePlayerScore(() -> holder, objective).set(lines.size() - i);
        }
    }

    private static Component buildTitle() {
        MutableComponent colorPart = Component.literal("Color")
                .withStyle(Style.EMPTY.withColor(0xFFFFFF).withBold(true));
        MutableComponent findPart = Component.literal("Find ")
                .withStyle(Style.EMPTY.withColor(0x55FFFF).withBold(true));
        return colorPart.append(findPart);
    }

    private static List<String> buildLines() {
        List<TotalWinsStore.Entry> top = TotalWinsStore.topEntries(5);
        List<String> lines = new ArrayList<>(MAX_LINES);

        lines.add("§7------------------");
        for (int i = 0; i < 5; i++) {
            if (i < top.size()) {
                TotalWinsStore.Entry e = top.get(i);
                String medal = switch (i) {
                    case 0 -> "§6#1 ";
                    case 1 -> "§7#2 ";
                    case 2 -> "§c#3 ";
                    default -> "§f#" + (i + 1) + " ";
                };
                lines.add(medal + "§f" + trimName(e.name(), 12) + " §a" + e.wins());
            } else {
                lines.add("§8#" + (i + 1) + " - §70");
            }
        }
        return lines;
    }

    private static String trimName(String name, int maxLen) {
        if (name == null || name.isBlank()) return "Unknown";
        return name.length() <= maxLen ? name : name.substring(0, maxLen);
    }

    private static String uniqueHolder(int index) {
        // Kombinasi invisible-style per baris agar selalu unik di scoreboard
        return "§" + Integer.toHexString(index & 0xF) + "§r§" + (index / 16);
    }
}