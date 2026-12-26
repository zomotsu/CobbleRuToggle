package dev.cobblerutoggle;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.client.ConfigScreenFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.neoforged.fml.config.ModConfig;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Fabric entry point (client only). The virtual pack is added to the client resource packs by
 * {@link dev.cobblerutoggle.mixin.PackRepositoryMixin}; Fabric API has no event for a pack made in memory.
 */
public final class CobbleRuToggleFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Platform.set(new Platform() {
            @Override
            public List<Path> modAssetDirectories() {
                return FabricLoader.getInstance().getAllMods().stream()
                        .flatMap(mod -> mod.findPath("assets").stream())
                        .filter(Files::isDirectory)
                        .toList();
            }

            @Override
            public Path configDirectory() {
                return FabricLoader.getInstance().getConfigDir();
            }
        });
        PlayerDictionary.createFolder();
        KeyBindingHelper.registerKeyBinding(QuickSwitch.KEY);
        KeyBindingHelper.registerKeyBinding(UntranslatedList.KEY);
        NeoForgeConfigRegistry.INSTANCE.register(CobbleRuToggle.MOD_ID, ModConfig.Type.CLIENT, ToggleConfig.SPEC);
        ConfigScreenFactoryRegistry.INSTANCE.register(CobbleRuToggle.MOD_ID, (mod, parent) -> new SettingsScreen(parent));
        ClientTickEvents.END_CLIENT_TICK.register(client -> CobbleRuToggle.onClientTick());
    }
}
