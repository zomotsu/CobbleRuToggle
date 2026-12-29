package dev.cobblerutoggle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.network.chat.Component;

/** The language names are switched to: the one from the settings, or a sensible one while the player has not chosen. */
final class SecondLanguage {
    static final String AUTO = "auto";
    private static final String JAPANESE = "ja_jp";

    private SecondLanguage() {
    }

    /** The second language for this game language. */
    static String of(String game) {
        return resolve(ToggleConfig.second(), game);
    }

    static String current() {
        String game = TogglePackEvents.selectedLanguage();
        return of(game == null ? LangRepository.ENGLISH : game);
    }

    /**
     * Two times the same language would leave nothing to switch, so then the choice counts as {@link #AUTO}: English,
     * and for a game in English the original names, the Japanese ones.
     */
    static String resolve(String chosen, String game) {
        boolean usable = chosen != null && chosen.matches("[a-z0-9_]+") && !chosen.equals(AUTO)
                && !chosen.equals(game) && !(isEnglish(chosen) && isEnglish(game));
        return usable ? chosen : isEnglish(game) ? JAPANESE : LangRepository.ENGLISH;
    }

    static boolean isEnglish(String language) {
        return language.startsWith("en_");
    }

    /** What a language calls itself: "Français". */
    static Component title(String code) {
        LanguageInfo info = info(code);
        return Component.literal(info == null ? code : info.name());
    }

    /** The same with its country, to tell two kinds of one language apart. */
    static Component fullTitle(String code) {
        LanguageInfo info = info(code);
        return info == null ? Component.literal(code) : info.toComponent();
    }

    private static LanguageInfo info(String code) {
        return Minecraft.getInstance().getLanguageManager().getLanguage(code);
    }
}
