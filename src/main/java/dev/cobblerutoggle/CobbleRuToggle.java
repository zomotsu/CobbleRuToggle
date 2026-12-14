package dev.cobblerutoggle;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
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
        // The config screen writes each click straight into the config, so the pack is never rebuilt from the
        // config event: a client tick checks the final values once no config screen is open any more. This also
        // catches the config file being edited by hand while the game runs.
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
            if (++ticks % 10 == 0) {
                TogglePackEvents.reloadIfChanged();
            }
        });
    }
}
