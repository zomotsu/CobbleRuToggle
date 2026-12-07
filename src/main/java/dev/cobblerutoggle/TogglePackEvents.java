package dev.cobblerutoggle;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.util.Optional;
import java.util.Set;

/** Registers the virtual pack and reloads resources when the config changes. */
public final class TogglePackEvents {
    private static final String PACK_ID = "mod/" + CobbleRuToggle.MOD_ID;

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
        // Optional, movable pack defaulting to TOP so players can enable/disable or reorder it
        // alongside other Russian resource packs in the Resource Packs menu.
        Pack pack = Pack.readMetaAndCreate(info, supplier, PackType.CLIENT_RESOURCES,
                new PackSelectionConfig(false, Pack.Position.TOP, false));
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }

    private static PackResources open(PackLocationInfo location) {
        Set<Category> disabled = LangRepository.currentDisabled();
        applied = disabled;
        return new TogglePackResources(location, LangRepository.build(disabled));
    }

    /** Reloads resources (same as F3+T) when the config differs from what the pack was built with. */
    public static void reloadIfChanged() {
        Set<Category> built = applied;
        if (built != null && !built.equals(LangRepository.currentDisabled())) {
            applied = LangRepository.currentDisabled();
            Minecraft mc = Minecraft.getInstance();
            mc.execute(mc::reloadResourcePacks);
        }
    }
}
