package dev.cobblerutoggle;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.EnumMap;
import java.util.Map;

/** Client config: the second language, one language switch per category, and the search in both languages. */
public final class ToggleConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final Map<Category, ModConfigSpec.EnumValue<Lang>> VALUES = new EnumMap<>(Category.class);

    static {
        VALUES.put(Category.POKEMON, define("pokemon"));
        VALUES.put(Category.MOVES, define("moves"));
        VALUES.put(Category.ABILITIES, define("abilities"));
        VALUES.put(Category.ITEMS, define("items"));
        VALUES.put(Category.NATURES, define("natures"));
    }

    private static final ModConfigSpec.ConfigValue<String> SECOND = BUILDER
            .comment("The second language, by its code in the game: en_us, ja_jp, fr_fr, de_de...",
                    "auto - English, or Japanese when the game itself is in English")
            .translation(CobbleRuToggle.MOD_ID + ".configuration.second").define("second_language", SecondLanguage.AUTO);

    private static final ModConfigSpec.BooleanValue SEARCH = BUILDER
            .comment("Search finds Pokemon, moves, abilities and items by their names in the game language, in the second language and in English")
            .translation(CobbleRuToggle.MOD_ID + ".configuration.search").define("search_both_languages", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private ToggleConfig() {
    }

    private static ModConfigSpec.EnumValue<Lang> define(String name) {
        return BUILDER.comment("Language of the names of " + name + ": NATIVE - the game language, EN - the second language, BOTH - both at once")
                .translation(CobbleRuToggle.MOD_ID + ".configuration." + name).defineEnum(name, Lang.NATIVE);
    }

    /** Current value of a category; the game language while the config is not loaded yet. */
    public static Lang get(Category category) {
        try {
            return VALUES.get(category).get();
        } catch (IllegalStateException notLoaded) {
            return Lang.NATIVE;
        }
    }

    static void set(Category category, Lang lang) {
        VALUES.get(category).set(lang);
    }

    /** The second language as written in the config: a code or {@link SecondLanguage#AUTO}. */
    static String second() {
        try {
            return SECOND.get();
        } catch (IllegalStateException notLoaded) {
            return SecondLanguage.AUTO;
        }
    }

    static void setSecond(String code) {
        SECOND.set(code);
    }

    /** Whether searches find things by both names, whichever is shown. */
    public static boolean searchBoth() {
        try {
            return SEARCH.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    static void setSearchBoth(boolean both) {
        SEARCH.set(both);
    }

    /** Current values of all categories. */
    public static Map<Category, Lang> all() {
        Map<Category, Lang> map = new EnumMap<>(Category.class);
        for (Category c : Category.values()) {
            map.put(c, get(c));
        }
        return map;
    }
}
