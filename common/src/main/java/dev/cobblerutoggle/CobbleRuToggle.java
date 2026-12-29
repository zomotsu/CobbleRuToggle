package dev.cobblerutoggle;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;

/**
 * Client-only mod: shows Cobblemon names in the game language, in a second one or in both, per category. The loader entry points
 * (CobbleRuToggleNeoForge, CobbleRuToggleFabric) connect this shared code to the game.
 */
public final class CobbleRuToggle {
    public static final String MOD_ID = "cobblerutoggle";
    /** What players see. The id and the names of the classes are from before 3.0.0 and stay: settings and packs depend on them. */
    public static final String NAME = "Cobblemon Dual Names";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static int ticks;

    private CobbleRuToggle() {
    }

    /**
     * Called at the end of every client tick. The config screen writes each click straight into the config, so the
     * pack is never rebuilt from a config event: the client checks the final values once no config screen is open
     * any more. This also catches the config file being edited by hand while the game runs,
     * and the player's dictionary being saved.
     */
    public static void onClientTick() {
        QuickSwitch.onClientTick(Minecraft.getInstance());
        UntranslatedList.onClientTick(Minecraft.getInstance());
        if (++ticks % 10 == 0) {
            TogglePackEvents.reloadIfChanged();
        }
    }
}
