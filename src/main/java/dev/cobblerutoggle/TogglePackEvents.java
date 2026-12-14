package dev.cobblerutoggle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.util.Optional;
import java.util.Set;

/** Registers the virtual pack and reloads resources when the config changes. */
public final class TogglePackEvents {
    /**
     * Not "mod/cobblerutoggle": NeoForge already gives that id to the hidden pack of this mod's own jar, and packs
     * with the same id replace each other in the pack repository.
     */
    private static final String PACK_ID = CobbleRuToggle.MOD_ID + ":virtual_lang";
    /** The only language this pack serves files for. */
    private static final String RUSSIAN = "ru_ru";

    /** Categories the currently loaded pack was built with; {@code null} until the pack is first opened. */
    private static volatile Set<Category> applied;

    private TogglePackEvents() {
    }

    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        PackLocationInfo info = new PackLocationInfo(PACK_ID, Component.literal("CobbleRuToggle"), PackSource.BUILT_IN, Optional.empty());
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
        // other Russian resource packs above it in the Resource Packs menu.
        Pack pack = Pack.readMetaAndCreate(info, supplier, PackType.CLIENT_RESOURCES,
                new PackSelectionConfig(true, Pack.Position.TOP, false));
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }

    private static PackResources open(PackLocationInfo location) {
        Set<Category> disabled = LangRepository.currentDisabled();
        applied = disabled;
        return new TogglePackResources(location, LangRepository.build(disabled));
    }

    /**
     * Reloads resources (same as F3+T) once the config differs from what the pack was built with. Runs on the client
     * thread. Never while a config screen is open (each click there changes the config at once, so Undo or switching
     * back and forth must not cost a reload), never during a reload, and only with Russian selected: the pack has no
     * other language, and choosing Russian later reloads the resources anyway, which rebuilds the pack.
     */
    public static void reloadIfChanged() {
        Set<Category> built = applied;
        if (built == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.getOverlay() != null || isConfigScreen(mc.screen)
                || !RUSSIAN.equalsIgnoreCase(mc.getLanguageManager().getSelected())) {
            return;
        }
        Set<Category> wanted = LangRepository.currentDisabled();
        if (!built.equals(wanted)) {
            applied = wanted;
            CobbleRuToggle.LOGGER.info("Name languages changed (EN: {}), reloading resources", wanted);
            mc.reloadResourcePacks();
        }
    }

    /** NeoForge's config screens: the mod list entry, its sections and its list editors. */
    private static boolean isConfigScreen(Screen screen) {
        return screen instanceof ConfigurationScreen || screen instanceof ConfigurationScreen.ConfigurationSectionScreen;
    }
}
