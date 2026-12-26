package dev.cobblerutoggle;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.Locale;

/** Language of a category's names. Shown as a cycle button in the config screen. */
public enum Lang implements TranslatableEnum {
    /** The language the game is set to. Called RU before 2.0.0: an old config value falls back to this default. */
    NATIVE,
    /** Both: {@code Чаризард (Charizard)}. */
    BOTH,
    EN;

    @Override
    public Component getTranslatedName() {
        return Component.translatable(CobbleRuToggle.MOD_ID + ".configuration.language." + name().toLowerCase(Locale.ROOT));
    }
}
