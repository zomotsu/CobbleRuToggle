package dev.cobblerutoggle;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.Locale;

/** Language of a category's names. Shown as a cycle button in the config screen. */
public enum Lang implements TranslatableEnum {
    RU,
    EN;

    @Override
    public Component getTranslatedName() {
        return Component.translatable(CobbleRuToggle.MOD_ID + ".configuration.language." + name().toLowerCase(Locale.ROOT));
    }
}
