package dev.cobblerutoggle;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/**
 * Client-only mod: per-category RU/EN switch for Cobblemon names. The loader entry points
 * (CobbleRuToggleNeoForge, CobbleRuToggleFabric) connect this shared code to the game.
 */
public final class CobbleRuToggle {
    public static final String MOD_ID = "cobblerutoggle";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static int ticks;

    private CobbleRuToggle() {
    }

    /**
     * Called at the end of every client tick. The config screen writes each click straight into the config, so the
     * pack is never rebuilt from a config event: the client checks the final values once no config screen is open
     * any more. This also catches the config file being edited by hand while the game runs.
     */
    public static void onClientTick() {
        if (++ticks % 10 == 0) {
            TogglePackEvents.reloadIfChanged();
        }
    }
}
