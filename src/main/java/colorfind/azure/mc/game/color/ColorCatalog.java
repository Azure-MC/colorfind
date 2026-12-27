package colorfind.azure.mc.game.color;

import colorfind.azure.mc.config.ColorFindConfig;
import colorfind.azure.mc.config.Lang;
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
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;

public final class ColorCatalog {
    private static final Logger LOGGER = LoggerFactory.getLogger("colorfind");
    private static final String RESOURCE_PATH = "/data/items-color.json";
    private static final Gson GSON = new Gson();
    private static final Type COLOR_LIST_TYPE = new TypeToken<List<ColorEntry>>() {}.getType();
    private static final Random RANDOM = new Random();

    private static volatile List<ColorEntry> colors = List.of();

    private ColorCatalog() {}

    public static synchronized void reload() {
        try (InputStream in = ColorCatalog.class.getResourceAsStream(RESOURCE_PATH)) {
            if (in == null) {
                colors = List.of();
                LOGGER.error("[ColorFind] Color config not found at '{}'.", RESOURCE_PATH);
                return;
            }
            List<ColorEntry> parsed = GSON.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), COLOR_LIST_TYPE);
            if (parsed == null || parsed.isEmpty()) {
                colors = List.of();
                LOGGER.error("[ColorFind] Color config '{}' is empty.", RESOURCE_PATH);
                return;
            }

            List<ColorEntry> valid = parsed.stream()
                    .filter(Objects::nonNull)
                    .map(r -> new ColorEntry(r.id(), r.displayName(), r.colorCode(), r.contains(), r.exclude(), r.exact()))
                    .filter(ColorEntry::isValid)
                    .toList();

            colors = List.copyOf(valid);
            if (colors.isEmpty()) {
                LOGGER.error("[ColorFind] No valid color entries in '{}'.", RESOURCE_PATH);
            } else {
                LOGGER.info("[ColorFind] Loaded {} color entries.", colors.size());
            }
        } catch (Exception e) {
            colors = List.of();
            LOGGER.error("[ColorFind] Failed to parse '{}'.", RESOURCE_PATH, e);
        }
    }

    public static List<ColorEntry> getColors() {
        return colors;
    }

    public static ColorEntry pickRandom() {
        List<ColorEntry> list = colors;
        return list.isEmpty() ? null : list.get(RANDOM.nextInt(list.size()));
    }

    /** Returns localized color name if available in Lang, falling back to ColorEntry#displayName(). */
    public static String displayName(ColorEntry entry) {
        if (entry == null) return "";
        String key = "color." + entry.id().toLowerCase(Locale.ROOT);
        String translated = Lang.tr(key);
        return translated.equals(key) ? entry.displayName() : translated;
    }

    /** Match order: exact -> exclude (reject first) -> contains. */
    public static boolean matchesItem(ItemStack stack, ColorEntry target) {
        if (stack == null || stack.isEmpty() || target == null) return false;

        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().toLowerCase(Locale.ROOT);
        if (target.exact().contains(path)) return true;
        if (target.exclude().stream().anyMatch(path::contains)) return false;
        return target.contains().stream().anyMatch(path::contains);
    }
}