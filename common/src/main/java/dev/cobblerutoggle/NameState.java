package dev.cobblerutoggle;

import java.util.EnumMap;
import java.util.Map;

/**
 * Everything the contents of the virtual pack depend on.
 *
 * @param names           language of each category's names
 * @param second          code of the second language
 * @param search          whether searches know both names of an item: their indexes are rebuilt with the resources
 * @param dictionaryStamp changes when the player's dictionary file does, 0 without a file
 */
public record NameState(Map<Category, Lang> names, String second, boolean search, long dictionaryStamp) {
    /**
     * What the quick switch key chooses after {@code now} (null: the settings apply): the second language and back. When the
     * settings are that already, the game language and back. Never both at once: that is only in the settings.
     */
    static Lang next(Lang now, Map<Category, Lang> settings) {
        if (now != null) {
            return null;
        }
        return settings.equals(uniform(Lang.EN)) ? Lang.NATIVE : Lang.EN;
    }

    /** End of the message key for the names in use: one language for all of them, or whatever the settings say. */
    static String message(Lang now, Map<Category, Lang> settings) {
        for (Lang lang : new Lang[]{Lang.NATIVE, Lang.EN}) {
            if (now == lang || now == null && settings.equals(uniform(lang))) {
                return lang == Lang.EN ? "en" : "native";
            }
        }
        return "settings";
    }

    static Map<Category, Lang> uniform(Lang lang) {
        Map<Category, Lang> map = new EnumMap<>(Category.class);
        for (Category c : Category.values()) {
            map.put(c, lang);
        }
        return map;
    }
}
