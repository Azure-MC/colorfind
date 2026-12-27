package colorfind.azure.mc.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ColorFindConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("colorfind.json");

    public static String language = "en";
    public static boolean sidebar = true;
    public static boolean firework = true;
    public static boolean clearInventory = true;
    public static boolean starterKit = true;
    public static boolean noRepeatItems = false;
    public static int defaultRounds = 10;

    private static final class Data {
        String language = "en";
        boolean sidebar = true;
        boolean firework = true;
        boolean clearInventory = true;
        boolean starterKit = true;
        boolean noRepeatItems = false;
        int defaultRounds = 10;
    }

    private ColorFindConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try {
            String json = Files.readString(FILE);
            Data d = GSON.fromJson(json, Data.class);
            if (d != null) {
                language = "id".equalsIgnoreCase(d.language) ? "id" : "en";
                sidebar = d.sidebar;
                firework = d.firework;
                clearInventory = d.clearInventory;
                starterKit = d.starterKit;
                defaultRounds = Math.max(1, Math.min(50, d.defaultRounds));
            }
        } catch (IOException ignored) {
            save();
        }
    }

    public static void save() {
        Data d = new Data();
        d.language = language;
        d.sidebar = sidebar;
        d.firework = firework;
        d.clearInventory = clearInventory;
        d.starterKit = starterKit;
        d.noRepeatItems = noRepeatItems;
        d.defaultRounds = defaultRounds;
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(d));
        } catch (IOException ignored) {}
    }
}