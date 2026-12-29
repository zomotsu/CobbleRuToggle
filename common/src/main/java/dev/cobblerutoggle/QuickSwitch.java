package dev.cobblerutoggle;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.Map;

/**
 * The key that switches all names to the second language and back to the player's settings. The settings themselves are never
 * changed, so a mix chosen per category is not lost.
 */
public final class QuickSwitch {
    public static final KeyMapping KEY = new KeyMapping("key." + CobbleRuToggle.MOD_ID + ".switch",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F8, "key.categories." + CobbleRuToggle.MOD_ID);

    /** What the key has chosen for every category; null when the player's settings apply. */
    private static volatile Lang chosen;

    private QuickSwitch() {
    }

    /** Languages in use now: the key's choice, else the settings. */
    public static Map<Category, Lang> current() {
        Lang all = chosen;
        return all == null ? ToggleConfig.all() : NameState.uniform(all);
    }

    /** The settings screen shows what is really used, so the key's choice ends there. */
    static void reset() {
        chosen = null;
    }

    static void onClientTick(Minecraft mc) {
        boolean pressed = false;
        while (KEY.consumeClick()) {
            pressed = true;
        }
        if (!pressed || mc.player == null || !LangRepository.supports(TogglePackEvents.selectedLanguage())) {
            return;
        }
        chosen = NameState.next(chosen, ToggleConfig.all());
        TogglePackEvents.reloadLanguage();
        mc.player.displayClientMessage(Component.translatable("message." + CobbleRuToggle.MOD_ID + "."
                + NameState.message(chosen, ToggleConfig.all()), Lang.EN.getTranslatedName()), true);
    }
}
