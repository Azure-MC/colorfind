package colorfind.azure.mc.game.color;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class ColorCatalog {
    private static final Logger LOGGER = LoggerFactory.getLogger("colorfind");
    private static final String PRIMARY_RESOURCE_PATH = "/data/colorfind/items-color.json";
    private static final String FALLBACK_RESOURCE_PATH = "/data/items-color.json";
    private static final Gson GSON = new Gson();
    private static final Type COLOR_LIST_TYPE = new TypeToken<List<ColorEntry>>() {}.getType();
    private static final Random RANDOM = new Random();

    private static volatile List<ColorEntry> colors = List.of();

    private ColorCatalog() {
    }

    /** Loads and validates color rules from the JSON resource, falling back to an empty list on error. */
    public static synchronized void reload() {
        String resolvedPath = PRIMARY_RESOURCE_PATH;
        InputStream stream = ColorCatalog.class.getResourceAsStream(PRIMARY_RESOURCE_PATH);
        if (stream == null) {
            resolvedPath = FALLBACK_RESOURCE_PATH;
            stream = ColorCatalog.class.getResourceAsStream(FALLBACK_RESOURCE_PATH);
            if (stream != null) {
                LOGGER.warn("[ColorFind] '{}' not found; loaded from fallback path '{}'.",
                    PRIMARY_RESOURCE_PATH, FALLBACK_RESOURCE_PATH);
            }
        }

        if (stream == null) {
            LOGGER.error("[ColorFind] Color config not found at '{}' or '{}'. Using empty catalog fallback.",
                PRIMARY_RESOURCE_PATH, FALLBACK_RESOURCE_PATH);
            colors = List.of();
            return;
        }

        try (InputStream in = stream;
             InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            List<ColorEntry> parsed = GSON.fromJson(reader, COLOR_LIST_TYPE);
            if (parsed == null || parsed.isEmpty()) {
                LOGGER.error("[ColorFind] Color config '{}' is empty. Using empty catalog fallback.", resolvedPath);
                colors = List.of();
                return;
            }

            List<ColorEntry> valid = new ArrayList<>();
            for (int i = 0; i < parsed.size(); i++) {
                ColorEntry raw = parsed.get(i);
                if (raw == null) {
                    LOGGER.warn("[ColorFind] Skipping null color entry at index {} in '{}'.", i, resolvedPath);
                    continue;
                }
                // Re-construct to guarantee Gson-deserialized fields pass through record normalization.
                ColorEntry normalized = new ColorEntry(
                    raw.id(),
                    raw.displayName(),
                    raw.colorCode(),
                    raw.contains(),
                    raw.exclude(),
                    raw.exact()
                );
                if (!normalized.isValid()) {
                    LOGGER.warn("[ColorFind] Skipping invalid color entry at index {} (id='{}') in '{}'.",
                        i, normalized.id(), resolvedPath);
                    continue;
                }
                valid.add(normalized);
            }

            colors = List.copyOf(valid);
            if (colors.isEmpty()) {
                LOGGER.error("[ColorFind] No valid color entries found in '{}'. Using empty catalog fallback.", resolvedPath);
            } else {
                LOGGER.info("[ColorFind] Loaded {} color entries from '{}'.", colors.size(), resolvedPath);
            }
        } catch (Exception e) {
            LOGGER.error("[ColorFind] Failed to parse '{}'. Using empty catalog fallback.", resolvedPath, e);
            colors = List.of();
        }
    }

    public static List<ColorEntry> getColors() {
        return colors;
    }

    /** Returns a random loaded color entry, or null if the catalog is empty. */
    public static ColorEntry pickRandom() {
        List<ColorEntry> list = colors;
        if (list.isEmpty()) {
            return null;
        }
        return list.get(RANDOM.nextInt(list.size()));
    }

    /**
     * Match order: exact -> exclude (reject first) -> contains.
     */
    public static boolean matchesItem(ItemStack stack, ColorEntry target) {
        if (stack == null || stack.isEmpty() || target == null) {
            return false;
        }

        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().toLowerCase(Locale.ROOT);

        // 1. exact match
        if (target.exact().contains(path)) {
            return true;
        }

        // 2. exclude match (reject before contains)
        for (String excluded : target.exclude()) {
            if (path.contains(excluded)) {
                return false;
            }
        }

        // 3. contains match
        for (String keyword : target.contains()) {
            if (path.contains(keyword)) {
                return true;
            }
        }

        return false;
    }
}
