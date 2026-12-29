package dev.cobblerutoggle;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;

import com.mojang.blaze3d.platform.InputConstants;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Writes the texts that still have no translation to a file in the format of the player's dictionary. */
public final class UntranslatedList {
    /** Not bound to a key until the player chooses one. */
    public static final KeyMapping KEY = new KeyMapping("key." + CobbleRuToggle.MOD_ID + ".untranslated",
            InputConstants.UNKNOWN.getValue(), "key.categories." + CobbleRuToggle.MOD_ID);

    private UntranslatedList() {
    }

    static void onClientTick(Minecraft mc) {
        boolean pressed = false;
        while (KEY.consumeClick()) {
            pressed = true;
        }
        String language = TogglePackEvents.selectedLanguage();
        if (!pressed || mc.player == null || language == null || SecondLanguage.isEnglish(language)) {
            return;
        }
        // Reads the files of every mod: not on the game's own thread.
        Util.ioPool().execute(() -> {
            Component message = save(language);
            mc.execute(() -> {
                if (mc.player != null) {
                    mc.player.displayClientMessage(message, false);
                }
            });
        });
    }

    private static Component save(String language) {
        Map<String, String> missing = LangRepository.untranslated(language);
        if (missing.isEmpty()) {
            return Component.translatable("message." + CobbleRuToggle.MOD_ID + ".all_translated");
        }
        Path file = PlayerDictionary.folder().resolve("untranslated_" + language + ".json");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, LangRepository.toJson(missing), StandardCharsets.UTF_8);
        } catch (IOException e) {
            CobbleRuToggle.LOGGER.warn("Cannot write {}: {}", file, e.toString());
            return Component.translatable("message." + CobbleRuToggle.MOD_ID + ".untranslated_failed", file.toString());
        }
        Component link = Component.literal(file.getFileName().toString()).withStyle(style -> style.applyFormat(ChatFormatting.UNDERLINE)
                .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, file.toAbsolutePath().toString())));
        return Component.translatable("message." + CobbleRuToggle.MOD_ID + ".untranslated", missing.size(), link);
    }
}
