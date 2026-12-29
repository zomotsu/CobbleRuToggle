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
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Virtual resource pack that only serves {@code assets/<ns>/lang/<game language>.json}, generated in memory. */
public final class TogglePackResources extends AbstractPackResources {
    private static final Pattern LANG_FILE = Pattern.compile("lang/([a-z0-9_]+)\\.json");
    private static final byte[] MCMETA =
            ("{\"pack\":{\"pack_format\":34,\"description\":\"" + CobbleRuToggle.NAME + "\"}}").getBytes(StandardCharsets.UTF_8);

    public TogglePackResources(PackLocationInfo location) {
        super(location);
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
        Matcher file = LANG_FILE.matcher(location.getPath());
        if (type == PackType.CLIENT_RESOURCES && file.matches()) {
            byte[] bytes = TogglePackEvents.contents(file.group(1)).get(location.getNamespace());
            if (bytes != null) {
                return () -> new ByteArrayInputStream(bytes);
            }
        }
        return null;
    }

    @Override
    public void listResources(PackType type, String namespace, String prefix, ResourceOutput output) {
        String language = TogglePackEvents.selectedLanguage();
        if (type != PackType.CLIENT_RESOURCES || language == null) {
            return;
        }
        String path = "lang/" + language + ".json";
        ResourceLocation file = ResourceLocation.tryBuild(namespace, path);
        if (file == null || !path.startsWith(prefix)) {
            return;
        }
        IoSupplier<InputStream> resource = getResource(type, file);
        if (resource != null) {
            output.accept(file, resource);
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == PackType.CLIENT_RESOURCES ? LangRepository.namespaces() : Set.of();
    }

    @Override
    public void close() {
    }
}
