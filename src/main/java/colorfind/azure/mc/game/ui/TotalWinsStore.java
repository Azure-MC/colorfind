package colorfind.azure.mc.game.ui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class TotalWinsStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("colorfind")
            .resolve("total-wins.json");

    private static Data data = new Data();
    private static boolean loaded = false;

    public record Entry(UUID uuid, String name, int wins) {}

    private static class Data {
        Map<String, Integer> wins = new HashMap<>();
        Map<String, String> names = new HashMap<>();
    }

    /** Load & save data from file  **/ 
    public static void load() {
        loaded = true;
        if (!Files.exists(FILE_PATH)) {
            data = new Data();
            return;
        }
        try (Reader reader = Files.newBufferedReader(FILE_PATH, StandardCharsets.UTF_8)) {
            Data parsed = GSON.fromJson(reader, Data.class);
            data = parsed != null ? parsed : new Data();
            if (data.wins == null) data.wins = new HashMap<>();
            if (data.names == null) data.names = new HashMap<>();
        } catch (IOException e) {
            data = new Data();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException ignored) {
        }
    }

    /* Update player name when join server */
    public static void recordPlayerName(UUID uuid, String name) {
        if (!loaded) load();
        if (uuid == null || name == null || name.isBlank()) return;
        String key = uuid.toString();
        if (!name.equals(data.names.get(key))) {
            data.names.put(key, name);
            save();
        }
    }

    /** Add win to player **/ 
    public static void addWin(UUID uuid, String name) {
        if (!loaded) load();
        if (uuid == null) return;
        String key = uuid.toString();
        if (name != null && !name.isBlank()) {
            data.names.put(key, name);
        }
        int nextWins = data.wins.getOrDefault(key, 0) + 1;
        data.wins.put(key, nextWins);
        save();
    }
    
    public static List<Entry> topEntries(int limit) {
        if (!loaded) load();

        Map<String, String> allNames = new HashMap<>(data.names);
        for (String key : data.wins.keySet()) {
            allNames.putIfAbsent(key, "Unknown");
        }

        return allNames.entrySet().stream()
                .map(e -> {
                    UUID uuid = UUID.fromString(e.getKey());
                    int wins = data.wins.getOrDefault(e.getKey(), 0);
                    return new Entry(uuid, e.getValue(), wins);
                })
                .sorted(Comparator
                        .comparingInt(Entry::wins).reversed()
                        .thenComparing(e -> e.name().toLowerCase(Locale.ROOT))
                        .thenComparing(e -> e.uuid().toString()))
                .limit(limit)
                .toList();
    }
}
