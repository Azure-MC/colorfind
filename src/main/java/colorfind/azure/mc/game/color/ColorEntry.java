package colorfind.azure.mc.game.color;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Immutable color definition loaded from JSON with normalized lowercase matching rules. */
public record ColorEntry(
    String id,
    String displayName,
    String colorCode,
    List<String> contains,
    List<String> exclude,
    List<String> exact
) {
    public ColorEntry {
        id = id == null ? "" : id.trim().toLowerCase(Locale.ROOT);
        displayName = displayName == null ? "" : displayName.trim();
        colorCode = colorCode == null ? "" : colorCode.trim();
        contains = normalizeList(contains);
        exclude = normalizeList(exclude);
        exact = normalizeList(exact);
    }

    /** Returns true when required metadata is present and at least one match rule is defined. */
    public boolean isValid() {
        return !id.isEmpty() && !displayName.isEmpty() && !colorCode.isEmpty()
            && (!exact.isEmpty() || !contains.isEmpty());
    }

    private static List<String> normalizeList(List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        List<String> normalized = new ArrayList<>(raw.size());
        for (String entry : raw) {
            if (entry != null) {
                String trimmed = entry.trim().toLowerCase(Locale.ROOT);
                if (!trimmed.isEmpty()) {
                    normalized.add(trimmed);
                }
            }
        }
        return List.copyOf(normalized);
    }
}
