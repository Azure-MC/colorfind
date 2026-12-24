package colorfind.azure.mc.game;

import colorfind.azure.mc.game.color.ColorCatalog;
import colorfind.azure.mc.game.color.ColorEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GameManager {
    private static RoundState state = RoundState.IDLE;
    private static int totalRounds = 0;
    private static int currentRound = 0;
    private static int ticksRemaining = 0;
    private static boolean roundClaimed = false;
    private static ColorEntry targetColor = null;

    private static final Map<UUID, Integer> scores = new HashMap<>();
    private static final Map<UUID, String> playerNames = new HashMap<>();
    private static final Map<UUID, Map<Item, Integer>> roundStartItemCounts = new HashMap<>();

    public static RoundState getState() {
        return state;
    }

    public static boolean startGame(MinecraftServer server, int rounds) {
        if (state != RoundState.IDLE && state != RoundState.FINISHED) {
            return false;
        }
        totalRounds = rounds;
        currentRound = 0;
        scores.clear();
        playerNames.clear();
        roundStartItemCounts.clear();
        startNextRound(server);
        return true;
    }

    public static void stopGame(MinecraftServer server) {
        state = RoundState.IDLE;
        targetColor = null;
        roundClaimed = false;
        ticksRemaining = 0;
        roundStartItemCounts.clear();
        broadcast(server, "§c[ColorFind] §fGame stopped.");
    }

    private static void startNextRound(MinecraftServer server) {
        ColorEntry picked = ColorCatalog.pickRandom();
        if (picked == null) {
            state = RoundState.IDLE;
            targetColor = null;
            broadcast(server, "§c[ColorFind] §fNo colors loaded from items-color.json.");
            return;
        }
        currentRound++;
        roundClaimed = false;
        roundStartItemCounts.clear();
        targetColor = picked;
        state = RoundState.SPINNING;
        ticksRemaining = 60; // 3s spin animated (20 tick = 1s)
        broadcast(server, "§e[ColorFind] §fRound " + currentRound + "/" + totalRounds + " - Spinning color...");
    }

    public static void onServerTick(MinecraftServer server) {
        if (state == RoundState.IDLE || state == RoundState.FINISHED)
            return;

        if (state == RoundState.SPINNING) {
            ticksRemaining--;
            // Every 6 ticks, show random effect in action bar
            if (ticksRemaining > 0 && ticksRemaining % 6 == 0) {
                ColorEntry randomPreview = ColorCatalog.pickRandom();
                if (randomPreview != null) {
                    broadcastActionBar(server,
                            "§7Rolling: " + randomPreview.colorCode() + "§l" + randomPreview.displayName());
                }
            }

            if (ticksRemaining <= 0) {
                state = RoundState.PLAYING;
                snapshotInventories(server);
                broadcastActionBar(server, "§fTarget: " + targetColor.colorCode() + "§l" + targetColor.displayName());
                broadcast(server, "§a[ColorFind] §fGet the item that is " + targetColor.colorCode() + "§l"
                        + targetColor.displayName() + "§f!");
            }
        } else if (state == RoundState.PLAYING) {
            checkPlayerItemDrops(server);
        } else if (state == RoundState.ROUND_END) {
            ticksRemaining--;
            if (ticksRemaining <= 0) {
                if (currentRound < totalRounds) {
                    startNextRound(server);
                } else {
                    finishGame(server);
                }
            }
        }
    }

    private static void snapshotInventories(MinecraftServer server) {
        roundStartItemCounts.clear();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            roundStartItemCounts.put(player.getUUID(), countItems(player.getInventory()));
        }
    }

    private static Map<Item, Integer> countItems(Inventory inventory) {
        Map<Item, Integer> counts = new HashMap<>();
        int size = inventory.getContainerSize();
        for (int i = 0; i < size; i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty()) {
                counts.merge(stack.getItem(), stack.getCount(), Integer::sum);
            }
        }
        return counts;
    }

    private static void checkPlayerItemDrops(MinecraftServer server) {
        if (roundClaimed || targetColor == null) {
            return;
        }

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID uuid = player.getUUID();
            Map<Item, Integer> baseline = roundStartItemCounts.get(uuid);
            if (baseline == null) {
                // Player joined mid-round; snapshot current inventory before tracking new drops
                roundStartItemCounts.put(uuid, countItems(player.getInventory()));
                continue;
            }

            Inventory inventory = player.getInventory();
            Map<Item, Integer> currentMatchingCounts = new HashMap<>();
            Map<Item, ItemStack> sampleStacks = new HashMap<>();

            int size = inventory.getContainerSize();
            for (int i = 0; i < size; i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty() && ColorCatalog.matchesItem(stack, targetColor)) {
                    Item item = stack.getItem();
                    currentMatchingCounts.merge(item, stack.getCount(), Integer::sum);
                    sampleStacks.putIfAbsent(item, stack);
                }
            }

            for (Map.Entry<Item, Integer> entry : currentMatchingCounts.entrySet()) {
                int startCount = baseline.getOrDefault(entry.getKey(), 0);
                if (entry.getValue() > startCount) {
                    onItemAcquired(server, player, sampleStacks.get(entry.getKey()));
                    return;
                }
            }
        }
    }

    public static void onItemAcquired(MinecraftServer server, ServerPlayer player, ItemStack stack) {
        if (state != RoundState.PLAYING || roundClaimed || targetColor == null) {
            return;
        }
        if (ColorCatalog.matchesItem(stack, targetColor)) {
            awardRoundPoint(server, player, stack);
        }
    }

    private static void awardRoundPoint(MinecraftServer server, ServerPlayer player, ItemStack matchedStack) {
        roundClaimed = true;
        roundStartItemCounts.clear();

        UUID uuid = player.getUUID();
        playerNames.put(uuid, player.getName().getString());
        int newScore = scores.getOrDefault(uuid, 0) + 1;
        scores.put(uuid, newScore);

        String itemName = matchedStack != null ? matchedStack.getItemName().getString() : "item";
        broadcast(server, "§a[ColorFind] §f" + player.getName().getString() + " got " + itemName + " ("
                + targetColor.colorCode() + targetColor.displayName() + "§f) (+1 poin, total: " + newScore + ")!");

        state = RoundState.ROUND_END;
        ticksRemaining = 80; // Wait 4s before next round
    }

    private static void finishGame(MinecraftServer server) {
        state = RoundState.FINISHED;
        roundStartItemCounts.clear();
        broadcast(server, "§6§l=== Final Score COLORFIND ===");

        if (scores.isEmpty()) {
            broadcast(server, "§fNo one get a score.");
            return;
        }

        scores.entrySet().stream()
                .sorted(Map.Entry.<UUID, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .forEach(entry -> {
                    String name = playerNames.getOrDefault(entry.getKey(), "Unknown");
                    broadcast(server, "§e- " + name + ": §a" + entry.getValue() + " poin");
                });
    }

    private static void broadcast(MinecraftServer server, String msg) {
        server.getPlayerList().broadcastSystemMessage(Component.literal(msg), false);
    }

    private static void broadcastActionBar(MinecraftServer server, String msg) {
        server.getPlayerList().broadcastSystemMessage(Component.literal(msg), true);
    }

}