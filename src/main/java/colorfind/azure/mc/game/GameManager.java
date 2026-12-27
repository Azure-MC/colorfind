package colorfind.azure.mc.game;

import colorfind.azure.mc.config.ColorFindConfig;
import colorfind.azure.mc.config.Lang;
import colorfind.azure.mc.game.color.ColorCatalog;
import colorfind.azure.mc.game.color.ColorEntry;
import colorfind.azure.mc.game.ui.TotalWinsSidebar;
import colorfind.azure.mc.game.ui.TotalWinsStore;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import it.unimi.dsi.fastutil.ints.IntList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class GameManager {
    private static RoundState state = RoundState.IDLE;
    private static int totalRounds = 0;
    private static int currentRound = 0;
    private static int ticksRemaining = 0;
    private static boolean roundClaimed = false;
    private static ColorEntry targetColor = null;
    private static String lastRoundColorId = null;

    private static final Map<UUID, Integer> scores = new HashMap<>();
    private static final Map<UUID, String> playerNames = new HashMap<>();
    private static final Map<UUID, Map<Item, Integer>> roundStartItemCounts = new HashMap<>();
    private static final Set<String> usedColors = new HashSet<>();
    private static final Set<Item> currentMatchUsedItems = new HashSet<>();
    private static final Set<Item> previousMatchUsedItems = new HashSet<>();

    public static RoundState getState() {
        return state;
    }

    /** Starts a new match and resets scores and round state; returns false if a game is already running. */
    public static boolean startGame(MinecraftServer server, int rounds) {
        if (state != RoundState.IDLE && state != RoundState.FINISHED) {
            return false;
        }
        totalRounds = rounds;
        currentRound = 0;
        lastRoundColorId = null;

        scores.clear();
        playerNames.clear();
        roundStartItemCounts.clear();
        usedColors.clear();

        startNextRound(server);
        return true;
    }

    public static boolean stopGame(MinecraftServer server) {
        if (state == RoundState.IDLE || state == RoundState.FINISHED) {
            return false;
        }

        state = RoundState.IDLE;
        targetColor = null;
        lastRoundColorId = null;
        roundClaimed = false;
        totalRounds = 0;
        currentRound = 0;
        ticksRemaining = 0;

        scores.clear();
        playerNames.clear();
        roundStartItemCounts.clear();
        usedColors.clear();
        resetRoundTracking();
        RoundTeleporter.reset();

        broadcastActionBar(server, "");
        return true;
    }

    /** Picks the next target color (avoiding duplicates within the current pool cycle) and starts spinning. */
    private static void startNextRound(MinecraftServer server) {
        ColorEntry picked = pickNextColor();
        if (picked == null) {
            state = RoundState.IDLE;
            targetColor = null;
            broadcast(server, Lang.tr("game.no_colors"));
            return;
        }
        currentRound++;
        roundClaimed = false;
        roundStartItemCounts.clear();
        targetColor = picked;
        state = RoundState.SPINNING;
        ticksRemaining = 80; // 4s spin animated (20 tick = 1s)
        RoundTeleporter.teleportPlayers(server, server.overworld()); // Random TP at start of new round
        StarterKit.applyToAll(server);

        broadcast(server, Lang.tr("round.spinning", currentRound, totalRounds));
        resetRoundTracking();
    }

    /** Selects a random unused color, resetting the pool cycle once all colors have been used. */
    private static ColorEntry pickNextColor() {
        List<ColorEntry> allColors = ColorCatalog.getColors();
        if (allColors.isEmpty()) {
            return null;
        }

        List<ColorEntry> available = new ArrayList<>();
        for (ColorEntry entry : allColors) {
            if (!usedColors.contains(entry.id())) {
                available.add(entry);
            }
        }

        if (available.isEmpty()) {
            usedColors.clear();
            for (ColorEntry entry : allColors) {
                if (allColors.size() <= 1 || !entry.id().equals(lastRoundColorId)) {
                    available.add(entry);
                }
            }
        }

        ColorEntry picked = available.get(ThreadLocalRandom.current().nextInt(available.size()));
        usedColors.add(picked.id());
        lastRoundColorId = picked.id();
        return picked;
    }

    /** Advances the round state machine (spinning -> playing -> round end) once per server tick. */
    public static void onServerTick(MinecraftServer server) {
        if (state == RoundState.IDLE || state == RoundState.FINISHED)
            return;

        if (state == RoundState.SPINNING) {
            ticksRemaining--;
            // Every 6 ticks, show random effect in action bar
            if (ticksRemaining > 0 && ticksRemaining % 6 == 0) {
                ColorEntry randomPreview = ColorCatalog.pickRandom();
                if (randomPreview != null) {
                    broadcastActionBar(server, Lang.tr(
                            "hud.rolling",
                            randomPreview.colorCode() + "§l" + colorDisplayName(randomPreview)
                    ));
                    playSoundToAll(server, SoundEvents.NOTE_BLOCK_HAT.value(), 0.7f, 1.2f);
                }
            }

            if (ticksRemaining <= 0) {
                state = RoundState.PLAYING;
                ticksRemaining = 0;
                snapshotInventories(server);
                broadcastFindHud(server);
                playSoundToAll(server, SoundEvents.NOTE_BLOCK_PLING.value(), 1.0f, 1.5f);
                broadcast(server, Lang.tr(
                        "round.find_prompt",
                        targetColor.colorCode() + "§l" + colorDisplayName(targetColor) + "§f"
                ));
            }
        } else if (state == RoundState.PLAYING) {
            ticksRemaining++;
            if (ticksRemaining % 20 == 0) {
                broadcastFindHud(server);
            }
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

    /** Display color to be searched in action bar **/
    private static void broadcastFindHud(MinecraftServer server) {
        if (targetColor == null) return;

        String hud = Lang.tr(
                "hud.find",
                targetColor.colorCode() + "§l" + colorDisplayName(targetColor),
                currentRound,
                totalRounds
        );
        broadcastActionBar(server, hud);
    }

    private static String colorDisplayName(ColorEntry entry) {
        String key = "color." + entry.id();
        String localized = Lang.tr(key);
        String name = localized.equals(key) ? entry.displayName() : localized;
        return name.toUpperCase(Locale.ROOT);
    }

    /** Captures each player's starting inventory counts so pre-existing items cannot score immediately. */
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

    /** Checks whether any player gained a new item matching the target color above their round baseline. */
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
                if (!stack.isEmpty() && ColorCatalog.matchesItem(stack, targetColor) && isItemAllowedForMatch(stack.getItem())) {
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

    /** Awards the current round point if the acquired stack matches the target color. */
    public static void onItemAcquired(MinecraftServer server, ServerPlayer player, ItemStack stack) {
        if (state != RoundState.PLAYING || roundClaimed || targetColor == null) {
            return;
        }
        if (!isItemAllowedForMatch(stack.getItem())) {
            return;
        }
        if (ColorCatalog.matchesItem(stack, targetColor)) {
            awardRoundPoint(server, player, stack);
        }
    }

    // Player get item function
    private static void awardRoundPoint(MinecraftServer server, ServerPlayer player, ItemStack matchedStack) {
        if (matchedStack != null && !matchedStack.isEmpty()) {
            currentMatchUsedItems.add(matchedStack.getItem());
        }
        roundClaimed = true;
        roundStartItemCounts.clear();

        UUID uuid = player.getUUID();
        playerNames.put(uuid, player.getName().getString());
        int newScore = scores.getOrDefault(uuid, 0) + 1;
        scores.put(uuid, newScore);

        String itemName = matchedStack != null ? matchedStack.getItemName().getString() : Lang.tr("item.fallback");
        broadcast(server, Lang.tr(
                "round.point_awarded",
                player.getName().getString(),
                targetColor.colorCode() + itemName + "§r§f",
                newScore
        ));

        playSoundToAll(server, SoundEvents.PLAYER_LEVELUP, 1.0f, 1.1f);

        state = RoundState.ROUND_END;
        ticksRemaining = (currentRound >= totalRounds) ? 20 : 120; // Wait 1s after last round, 6s otherwise
    }

    /** Ends the match and broadcasts the top 5 players ordered by score. */
    private static void finishGame(MinecraftServer server) {
        state = RoundState.FINISHED;
        roundStartItemCounts.clear();
        usedColors.clear();
        lastRoundColorId = null;
        broadcastActionBar(server, "");
        broadcast(server, Lang.tr("game.final_header"));

        // Reset used items when match ends
        previousMatchUsedItems.clear();
        previousMatchUsedItems.addAll(currentMatchUsedItems);
        currentMatchUsedItems.clear();

        if (scores.isEmpty()) {
            broadcast(server, Lang.tr("game.no_scores"));
            RoundTeleporter.reset();
            return;
        }

        // Get top 5 player
        List<Map.Entry<UUID, Integer>> sorted = scores.entrySet().stream()
            .sorted(Map.Entry.<UUID, Integer>comparingByValue(Comparator.reverseOrder()))
            .limit(5)
            .toList();

        for (Map.Entry<UUID, Integer> entry : sorted) {
            String name = playerNames.getOrDefault(entry.getKey(), Lang.tr("player.unknown"));
            broadcast(server, Lang.tr("game.score_entry", name, entry.getValue()));
        }

        // Winner function, update total wins & spawn firework
        Map.Entry<UUID, Integer> topEntry = sorted.get(0);
        UUID winnerId = topEntry.getKey();
        String winnerName = playerNames.getOrDefault(winnerId, Lang.tr("player.unknown"));

        TotalWinsStore.addWin(winnerId, winnerName);
        TotalWinsSidebar.refresh(server);

        ServerPlayer winner = server.getPlayerList().getPlayer(winnerId);
        playSoundToAll(server, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE.value(), 1.0f, 1.0f);
        if (winner != null && ColorFindConfig.firework) {
            spawnWinnerFireworks(winner);
        }
        RoundTeleporter.reset();
    }

    // Show broadcast message function
    private static void broadcast(MinecraftServer server, String msg) {
        server.getPlayerList().broadcastSystemMessage(Component.literal(msg), false);
    }

    private static void broadcastActionBar(MinecraftServer server, String msg) {
        server.getPlayerList().broadcastSystemMessage(Component.literal(msg), true);
    }

    // Sound function
    private static void playSoundToAll(MinecraftServer server, SoundEvent sound, float volume, float pitch) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.connection.send(new ClientboundSoundPacket(
                    BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
                    SoundSource.PLAYERS,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    volume,
                    pitch,
                    player.level().getRandom().nextLong()));
        }
    }

    // Firework function
    private static void spawnWinnerFireworks(ServerPlayer winner) {
        if (!(winner.level() instanceof ServerLevel level)) {
            return;
        }

        int[][] offsets = {
            { 2, -1 },
            { -2, 2 },
            { 2, -2 },
            { 2, 2 },
            { -2, -1 }
        };
        int[] colors = { 0xFF5555, 0xFFAA00, 0x55FF55, 0x55FFFF, 0xFF55FF };
        int[] fadeColors = { 0xFFFF55, 0xFFFFFF, 0x55FFAA, 0x5555FF, 0xFFAAAA };
        int[] flights = { 1, 2, 1, 2, 1 };

        for (int i = 0; i < offsets.length; i++) {
            ItemStack fireworkStack = createFireworkStack(colors[i], fadeColors[i], flights[i]);
            double x = winner.getX() + offsets[i][0];
            double y = winner.getY() + 0.5;
            double z = winner.getZ() + offsets[i][1];

            FireworkRocketEntity rocket = new FireworkRocketEntity(level, x, y, z, fireworkStack);
            level.addFreshEntity(rocket);
        }
    }

    private static ItemStack createFireworkStack(int colorRgb, int fadeColorRgb, int flight) {
        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
        FireworkExplosion explosion = new FireworkExplosion(
                FireworkExplosion.Shape.LARGE_BALL,
                IntList.of(colorRgb),
                IntList.of(fadeColorRgb),
                true,
                true
        );
        stack.set(DataComponents.FIREWORKS, new Fireworks(flight, List.of(explosion)));
        return stack;
    }

    // Exclusive item match
    private static boolean isItemAllowedForMatch(Item item) {
        if (!ColorFindConfig.noRepeatItems) {
            return true;
        }
        return !previousMatchUsedItems.contains(item);
    }

    private static final Map<UUID, int[]> lastInventoryCounts = new HashMap<>();

    public static boolean isPlaying() {
        return state == RoundState.PLAYING && !roundClaimed && targetColor != null;
    }

    public static void resetRoundTracking() {
        lastInventoryCounts.clear();
    }

    public static int[] getLastCounts(UUID playerId) {
        return lastInventoryCounts.get(playerId);
    }

    public static void setLastCounts(UUID playerId, int[] counts) {
        lastInventoryCounts.put(playerId, counts);
    }
}