package dev.cobblerutoggle;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;

import java.util.Map;
import java.util.Optional;

/** Registers the virtual pack and reloads resources when the config changes. */
public final class TogglePackEvents {
    /**
     * Not "mod/cobblerutoggle": NeoForge already gives that id to the hidden pack of this mod's own jar, and packs
     * with the same id replace each other in the pack repository.
     */
    private static final String PACK_ID = CobbleRuToggle.MOD_ID + ":virtual_lang";

    /** What the currently loaded texts were built with; {@code null} until a language is loaded. */
    private static volatile NameState applied;

    private TogglePackEvents() {
    }

    /** The virtual pack, for the client resource packs; null if it cannot be created. */
    public static Pack createPack() {
        PackLocationInfo info = new PackLocationInfo(PACK_ID, Component.literal(CobbleRuToggle.NAME), PackSource.BUILT_IN, Optional.empty());
        Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
            @Override
            public PackResources openPrimary(PackLocationInfo location) {
                return open(location);
            }

            @Override
            public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
                return open(location);
            }
        };
        // Required (always enabled) but not fixed: starts on TOP, and players can still move
        // other language packs above it in the Resource Packs menu.
        return Pack.readMetaAndCreate(info, supplier, PackType.CLIENT_RESOURCES,
                new PackSelectionConfig(true, Pack.Position.TOP, false));
    }

    private static PackResources open(PackLocationInfo location) {
        return new TogglePackResources(location);
    }

    /** Files of the pack for a language, by the current settings. The game reads them while it loads the language. */
    static Map<String, byte[]> contents(String language) {
        // The game reads English under every other language: those texts are only its fallback and stay as they are.
        if (LangRepository.ENGLISH.equals(language) && !language.equals(selectedLanguage())) {
            return Map.of();
        }
        NameState state = LangRepository.currentState(language);
        applied = state;
        return LangRepository.build(language, state);
    }

    /** Code of the game language, such as {@code ru_ru}; null while the game is still starting. */
    static String selectedLanguage() {
        Minecraft mc = Minecraft.getInstance();
        return mc == null || mc.getLanguageManager() == null ? null : mc.getLanguageManager().getSelected();
    }

    /**
     * Reloads resources (same as F3+T) once the settings differ from what the pack was built with. Runs on the client
     * thread. Never while the settings are open (each click there changes the config at once, so switching
     * back and forth must not cost a reload) and never during a reload.
     */
    public static void reloadIfChanged() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof SettingsScreen || mc.screen instanceof SecondLanguageScreen) {
            QuickSwitch.reset();
            return;
        }
        NameState built = applied;
        String language = selectedLanguage();
        if (built == null || mc.getOverlay() != null || !LangRepository.supports(language)) {
            return;
        }
        NameState wanted = LangRepository.currentState(language);
        if (!built.equals(wanted)) {
            applied = wanted;
            CobbleRuToggle.LOGGER.info("Name languages changed ({}, second {}), reloading resources", wanted.names(), wanted.second());
            mc.reloadResourcePacks();
        }
    }

    /**
     * Reloads only the texts, without the loading screen. Recipe viewers index names on a full reload, but the search
     * in both languages gives them both names anyway.
     */
    static void reloadLanguage() {
        Minecraft mc = Minecraft.getInstance();
        mc.getLanguageManager().onResourceManagerReload(mc.getResourceManager());
    }
}
