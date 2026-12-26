package dev.cobblerutoggle;

import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/** NeoForge entry point (client only). */
@Mod(value = CobbleRuToggle.MOD_ID, dist = Dist.CLIENT)
public final class CobbleRuToggleNeoForge {
    public CobbleRuToggleNeoForge(IEventBus modBus, ModContainer container) {
        Platform.set(new Platform() {
            @Override
            public List<Path> modAssetDirectories() {
                return ModList.get().getModFiles().stream()
                        .map(info -> info.getFile().findResource("assets"))
                        .filter(Objects::nonNull)
                        .filter(Files::isDirectory)
                        .toList();
            }

            @Override
            public Path configDirectory() {
                return FMLPaths.CONFIGDIR.get();
            }
        });
        PlayerDictionary.createFolder();
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.register(QuickSwitch.KEY);
            event.register(UntranslatedList.KEY);
        });
        container.registerConfig(ModConfig.Type.CLIENT, ToggleConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new SettingsScreen(parent));

        modBus.addListener((AddPackFindersEvent event) -> {
            if (event.getPackType() == PackType.CLIENT_RESOURCES) {
                Pack pack = TogglePackEvents.createPack();
                if (pack != null) {
                    event.addRepositorySource(consumer -> consumer.accept(pack));
                }
            }
        });
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> CobbleRuToggle.onClientTick());
    }
}
