package dev.cobblerutoggle;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/** Client-only mod: per-category RU/EN switch for Cobblemon names. */
@Mod(value = CobbleRuToggle.MOD_ID, dist = Dist.CLIENT)
public final class CobbleRuToggle {
    public static final String MOD_ID = "cobblerutoggle";
    public static final Logger LOGGER = LogUtils.getLogger();

    private int ticks;

    public CobbleRuToggle(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ToggleConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modBus.addListener(TogglePackEvents::onAddPackFinders);
        modBus.addListener(ModConfigEvent.Reloading.class, event -> {
            if (event.getConfig().getSpec() == ToggleConfig.SPEC) {
                TogglePackEvents.reloadIfChanged();
            }
        });
        // Fallback: also catches the config screen saving and the config loading after the first pack build.
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
            if (++ticks % 20 == 0) {
                TogglePackEvents.reloadIfChanged();
            }
        });
    }
}
