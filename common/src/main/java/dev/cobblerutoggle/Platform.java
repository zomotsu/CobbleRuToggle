package dev.cobblerutoggle;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/** What the shared code needs from the mod loader. NeoForge and Fabric each set their own at startup. */
public interface Platform {
    /** The {@code assets} folder of every installed mod file that has one, Minecraft included. */
    List<Path> modAssetDirectories();

    /** The game's {@code config} folder. */
    Path configDirectory();

    static Platform get() {
        return Holder.platform;
    }

    static void set(Platform platform) {
        Holder.platform = Objects.requireNonNull(platform);
    }

    final class Holder {
        private static Platform platform;

        private Holder() {
        }
    }
}
