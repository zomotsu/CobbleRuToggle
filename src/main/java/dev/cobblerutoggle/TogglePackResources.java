package dev.cobblerutoggle;

import net.minecraft.FileUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;

/** Virtual resource pack that only serves {@code assets/<ns>/lang/ru_ru.json}, generated in memory. */
public final class TogglePackResources extends AbstractPackResources {
    private static final String LANG_FILE = "lang/ru_ru.json";
    private static final byte[] MCMETA =
            "{\"pack\":{\"pack_format\":34,\"description\":\"CobbleRuToggle\"}}".getBytes(StandardCharsets.UTF_8);

    private final Map<String, byte[]> files;

    public TogglePackResources(PackLocationInfo location, Map<String, byte[]> files) {
        super(location);
        this.files = files;
    }

    @Override
    public IoSupplier<InputStream> getRootResource(String... elements) {
        if (elements.length == 1 && "pack.mcmeta".equals(elements[0])) {
            return () -> new ByteArrayInputStream(MCMETA);
        }
        return null;
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
        if (type == PackType.CLIENT_RESOURCES && LANG_FILE.equals(location.getPath())) {
            byte[] bytes = files.get(location.getNamespace());
            if (bytes != null) {
                return () -> new ByteArrayInputStream(bytes);
            }
        }
        return null;
    }

    @Override
    public void listResources(PackType type, String namespace, String prefix, ResourceOutput output) {
        if (type == PackType.CLIENT_RESOURCES && files.containsKey(namespace) && LANG_FILE.startsWith(prefix)) {
            output.accept(ResourceLocation.fromNamespaceAndPath(namespace, LANG_FILE), getResource(type, ResourceLocation.fromNamespaceAndPath(namespace, LANG_FILE)));
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.CLIENT_RESOURCES ? files.keySet() : Set.of();
    }

    @Override
    public void close() {
    }
}
