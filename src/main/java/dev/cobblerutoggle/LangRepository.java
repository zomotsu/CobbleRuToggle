package dev.cobblerutoggle;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Builds the {@code ru_ru.json} files of the virtual pack: our embedded Russian translation, where every
 * key of a category switched to EN is replaced by the English value from the mods' own {@code en_us.json}.
 */
public final class LangRepository {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    /** namespace -> embedded Russian translation. Loaded once. */
    private static Map<String, Map<String, String>> embedded;
    /** namespace -> (key -> English value) for every switchable name key of every installed mod. Loaded once. */
    private static Map<String, Map<String, String>> english;

    private static Set<Category> lastDisabled;
    private static Map<String, byte[]> lastResult;

    private LangRepository() {
    }

    /** Disabled categories (those set to EN) from the config; RU for everything when the config is not loaded yet. */
    public static Set<Category> currentDisabled() {
        EnumSet<Category> set = EnumSet.noneOf(Category.class);
        for (Category c : Category.values()) {
            if (ToggleConfig.get(c) == Lang.EN) {
                set.add(c);
            }
        }
        return set;
    }

    /** Pack contents for the given state: namespace -> bytes of {@code lang/ru_ru.json}. */
    public static synchronized Map<String, byte[]> build(Set<Category> disabled) {
        if (lastResult != null && disabled.equals(lastDisabled)) {
            return lastResult;
        }
        Map<String, Map<String, String>> base = loadEmbedded();
        Map<String, Map<String, String>> en = disabled.isEmpty() ? Map.of() : loadEnglish();

        Map<String, byte[]> result = new LinkedHashMap<>();
        List<String> namespaces = new ArrayList<>(base.keySet());
        for (String ns : en.keySet()) {
            if (!base.containsKey(ns)) {
                namespaces.add(ns);
            }
        }
        for (String ns : namespaces) {
            Map<String, String> out = new LinkedHashMap<>(base.getOrDefault(ns, Map.of()));
            if (!disabled.isEmpty()) {
                out.keySet().removeIf(k -> disabled.contains(KeyRules.categoryOf(k)));
                for (Map.Entry<String, String> e : en.getOrDefault(ns, Map.of()).entrySet()) {
                    if (disabled.contains(KeyRules.categoryOf(e.getKey()))) {
                        out.put(e.getKey(), e.getValue());
                    }
                }
            }
            if (!out.isEmpty()) {
                result.put(ns, GSON.toJson(out).getBytes(StandardCharsets.UTF_8));
            }
        }
        lastDisabled = EnumSet.copyOf(disabled.isEmpty() ? EnumSet.noneOf(Category.class) : disabled);
        lastResult = result;
        CobbleRuToggle.LOGGER.info("Built virtual language pack: {} namespaces, disabled categories {}", result.size(), disabled);
        return result;
    }

    private static Map<String, Map<String, String>> loadEmbedded() {
        if (embedded != null) {
            return embedded;
        }
        Map<String, Map<String, String>> map = new LinkedHashMap<>();
        try (InputStream idx = LangRepository.class.getResourceAsStream("/cobblerutoggle/ru/index.txt")) {
            if (idx != null) {
                for (String line : new String(idx.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                    String ns = line.trim();
                    if (ns.isEmpty()) {
                        continue;
                    }
                    try (InputStream in = LangRepository.class.getResourceAsStream("/cobblerutoggle/ru/" + ns + ".json")) {
                        if (in != null) {
                            map.put(ns, parseStrings(in, false));
                        }
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            CobbleRuToggle.LOGGER.error("Cannot read the embedded translation", e);
        }
        embedded = map;
        return map;
    }

    /** Scans {@code assets/<ns>/lang/en_us.json} in every loaded mod, keeping only switchable name keys. */
    private static Map<String, Map<String, String>> loadEnglish() {
        if (english != null) {
            return english;
        }
        Map<String, Map<String, String>> map = new HashMap<>();
        for (IModFileInfo info : ModList.get().getModFiles()) {
            Path assets = info.getFile().findResource("assets");
            if (!Files.isDirectory(assets)) {
                continue;
            }
            try (Stream<Path> dirs = Files.list(assets)) {
                for (Path dir : (Iterable<Path>) dirs::iterator) {
                    Path file = dir.resolve("lang").resolve("en_us.json");
                    if (!Files.isRegularFile(file)) {
                        continue;
                    }
                    String ns = dir.getFileName().toString();
                    if (ns.endsWith("/")) {
                        ns = ns.substring(0, ns.length() - 1);
                    }
                    try (InputStream in = Files.newInputStream(file)) {
                        Map<String, String> all = parseStrings(in, true);
                        if (!all.isEmpty()) {
                            map.computeIfAbsent(ns, k -> new LinkedHashMap<>()).putAll(all);
                        }
                    } catch (IOException | RuntimeException e) {
                        CobbleRuToggle.LOGGER.warn("Cannot read {}: {}", file, e.toString());
                    }
                }
            } catch (IOException e) {
                CobbleRuToggle.LOGGER.warn("Cannot list {}: {}", assets, e.toString());
            }
        }
        english = map;
        return map;
    }

    /** Reads a flat JSON object of strings (UTF-8, optional BOM); with {@code namesOnly} keeps only switchable names. */
    static Map<String, String> parseStrings(InputStream in, boolean namesOnly) throws IOException {
        byte[] bytes = in.readAllBytes();
        int offset = bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF ? 3 : 0;
        Map<String, String> out = new LinkedHashMap<>();
        try (Reader r = new InputStreamReader(new java.io.ByteArrayInputStream(bytes, offset, bytes.length - offset), StandardCharsets.UTF_8)) {
            JsonObject obj = JsonParser.parseReader(r).getAsJsonObject();
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                if (!e.getValue().isJsonPrimitive()) {
                    continue;
                }
                if (namesOnly && KeyRules.categoryOf(e.getKey()) == null) {
                    continue;
                }
                out.put(e.getKey(), e.getValue().getAsString());
            }
        }
        return out;
    }
}
