package dev.cobblerutoggle;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.client.ConfigScreenFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Fabric entry point (client only). The virtual pack is added to the client resource packs by
 * {@link dev.cobblerutoggle.mixin.PackRepositoryMixin}; Fabric API has no event for a pack made in memory.
 */
public final class CobbleRuToggleFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Platform.set(() -> FabricLoader.getInstance().getAllMods().stream()
                .flatMap(mod -> mod.findPath("assets").stream())
                .filter(Files::isDirectory)
                .toList());
        NeoForgeConfigRegistry.INSTANCE.register(CobbleRuToggle.MOD_ID, ModConfig.Type.CLIENT, ToggleConfig.SPEC);
        ConfigScreenFactoryRegistry.INSTANCE.register(CobbleRuToggle.MOD_ID, ConfigurationScreen::new);
        ClientTickEvents.END_CLIENT_TICK.register(client -> CobbleRuToggle.onClientTick());
    }
}
