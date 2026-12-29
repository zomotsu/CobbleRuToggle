package dev.cobblerutoggle;

import java.util.LinkedHashMap;
import java.util.Map;

/** Applies the chosen name languages and the player's dictionary. Pure Java, unit tested without the game. */
public final class NameMerger {
    private NameMerger() {
    }

    /**
     * Contents of one language file.
     *
     * @param base       translation bundled with this mod (empty for languages it has none for)
     * @param own        switchable names from the installed mods in the game language, or English where it has none
     * @param second     switchable names from the installed mods in the second language
     * @param dictionary the player's own translations: always win, over every setting
     */
    public static Map<String, String> merge(Map<String, String> base, Map<String, String> own, Map<String, String> second,
                                            Map<String, String> dictionary, Map<Category, Lang> names) {
        Map<String, String> out = new LinkedHashMap<>(base);
        for (Map.Entry<String, String> e : second.entrySet()) {
            Category category = KeyRules.categoryOf(e.getKey());
            Lang lang = category == null ? Lang.NATIVE : names.getOrDefault(category, Lang.NATIVE);
            if (lang == Lang.EN) {
                out.put(e.getKey(), e.getValue());
            } else if (lang == Lang.BOTH) {
                String translated = base.getOrDefault(e.getKey(), own.get(e.getKey()));
                out.put(e.getKey(), both(translated, e.getValue()));
            }
        }
        // A name the second language does not have stays as it is.
        out.putAll(dictionary);
        return out;
    }

    /** {@code Чаризард (Charizard)}; just the second name when there is no translation or it is the same. */
    static String both(String own, String second) {
        if (own == null || own.isBlank() || own.equalsIgnoreCase(second)) {
            return second;
        }
        return own + " (" + second + ")";
    }
}
