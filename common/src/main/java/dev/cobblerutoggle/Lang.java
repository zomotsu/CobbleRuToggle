package dev.cobblerutoggle;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.Locale;

/** Language of a category's names. Shown as a cycle button in the config screen. */
public enum Lang implements TranslatableEnum {
    /** The language the game is set to. Called RU before 2.0.0: an old config value falls back to this default. */
    NATIVE,
    /** The second language. Called EN because it was always English before 3.0.0: old config files stay valid. */
    EN,
    /** Both: {@code Чаризард (Charizard)}, the game language first. */
    BOTH;

    @Override
    public Component getTranslatedName() {
        if (this == EN) {
            return SecondLanguage.title(SecondLanguage.current());
        }
        return Component.translatable(CobbleRuToggle.MOD_ID + ".configuration.language." + name().toLowerCase(Locale.ROOT));
    }
}
