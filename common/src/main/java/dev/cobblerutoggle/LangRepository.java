package dev.cobblerutoggle;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Builds the language files of the virtual pack. For Russian that is our embedded translation, for other languages only
 * the names that are switched away from the game language: both come from the mods' own language files.
 */
public final class LangRepository {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final String ENGLISH = "en_us";
    /** The only language this mod has its own translation for. */
    private static final String RUSSIAN = "ru_ru";

    /** namespace -> embedded Russian translation. Loaded once. */
    private static Map<String, Map<String, String>> embedded;
    /** namespace -> its lang folders in the installed mods. Loaded once. */
    private static Map<String, List<Path>> langFolders;
    /** language -> namespace -> switchable names from the installed mods. */
    private static final Map<String, Map<String, Map<String, String>>> NAMES = new ConcurrentHashMap<>();

    /** language -> translation key -> name, for searching. */
    private static final Map<String, Map<String, String>> SEARCH = new ConcurrentHashMap<>();
    /** Mods whose texts mention these are Cobblemon and its addons. */
    private static final Pattern ABOUT_COBBLEMON = Pattern.compile("(?iu)cobblemon|pok[eé]mon");
    private static final Pattern FORMATTING = Pattern.compile("§.|%(\\d+\\$)?[\\d.]*[a-z%]|<[^>]*>");
    private static final Pattern WORD = Pattern.compile("\\p{L}{2}");

    private static String lastLanguage;
    private static NameState lastState;
    private static Map<String, byte[]> lastResult;

    private LangRepository() {
    }

    /** Whether names can be switched in this game language: any but the English ones. */
    public static boolean supports(String language) {
        return language != null && !language.startsWith("en_");
    }

    /** What the pack should contain now. */
    public static NameState currentState(String language) {
        return new NameState(QuickSwitch.current(), ToggleConfig.searchBoth(), PlayerDictionary.stamp(language));
    }

    /** Every namespace the pack may ever have a file for: known up front, because the game asks only once per reload. */
    public static synchronized Set<String> namespaces() {
        Set<String> all = new TreeSet<>(loadEmbedded().keySet());
        all.addAll(langFolders().keySet());
        return all;
    }

    /** Pack contents for the given state: namespace -> bytes of {@code lang/<language>.json}. */
    public static synchronized Map<String, byte[]> build(String language, NameState state) {
        if (!supports(language)) {
            return Map.of();
        }
        if (lastResult != null && language.equals(lastLanguage) && state.equals(lastState)) {
            return lastResult;
        }
        Map<String, Map<String, String>> base = RUSSIAN.equals(language) ? loadEmbedded() : Map.of();
        boolean switched = state.names().values().stream().anyMatch(l -> l != Lang.NATIVE);
        boolean both = state.names().containsValue(Lang.BOTH);
        Map<String, Map<String, String>> english = switched ? names(ENGLISH) : Map.of();
        Map<String, Map<String, String>> own = both ? names(language) : Map.of();
        Map<String, String> dictionary = PlayerDictionary.read(language);

        Map<String, byte[]> result = new LinkedHashMap<>();
        for (String ns : namespaces()) {
            // The dictionary goes into every namespace: the game reads them one after another and the last one wins.
            Map<String, String> out = NameMerger.merge(base.getOrDefault(ns, Map.of()), own.getOrDefault(ns, Map.of()),
                    english.getOrDefault(ns, Map.of()), dictionary, state.names());
            if (!out.isEmpty()) {
                result.put(ns, GSON.toJson(out).getBytes(StandardCharsets.UTF_8));
            }
        }
        lastLanguage = language;
        lastState = state;
        lastResult = result;
        CobbleRuToggle.LOGGER.info("Built virtual language pack: {}, {} namespaces, names {}, {} dictionary entries",
                language, result.size(), state.names(), dictionary.size());
        return result;
    }

    /** The name in English and in the game language, whichever of them is shown now; empty if the key is not a name. */
    static List<String> names(String language, String key) {
        List<String> found = new ArrayList<>();
        for (String code : List.of(ENGLISH, language)) {
            String name = name(code, key);
            if (name != null) {
                found.add(name);
            }
        }
        return found;
    }

    static String englishName(String key) {
        return name(ENGLISH, key);
    }

    /** The name in one language, whatever is shown now; null if the key is not a name or has none in this language. */
    static String name(String language, String key) {
        return KeyRules.isSearchable(key) ? searchable(language).get(key) : null;
    }

    private static synchronized Map<String, String> searchable(String language) {
        Map<String, String> known = SEARCH.get(language);
        if (known == null) {
            known = new HashMap<>();
            for (List<Path> folders : langFolders().values()) {
                for (Path folder : folders) {
                    known.putAll(readFile(folder.resolve(language + ".json"), KeyRules::isSearchable));
                }
            }
            if (RUSSIAN.equals(language)) {
                for (Map<String, String> texts : loadEmbedded().values()) {
                    known.putAll(texts);
                }
            }
            SEARCH.put(language, known);
        }
        return known;
    }

    /** English texts of Cobblemon and its addons that nobody has translated: neither the mod itself, nor this mod, nor the player. */
    static synchronized Map<String, String> untranslated(String language) {
        Map<String, String> translated = new HashMap<>(PlayerDictionary.read(language));
        if (RUSSIAN.equals(language)) {
            loadEmbedded().values().forEach(translated::putAll);
        }
        Map<String, Map<String, String>> english = new TreeMap<>();
        langFolders().forEach((ns, folders) -> {
            for (Path folder : folders) {
                translated.putAll(readFile(folder.resolve(language + ".json"), key -> true));
                english.computeIfAbsent(ns, k -> new LinkedHashMap<>()).putAll(readFile(folder.resolve(ENGLISH + ".json"), key -> true));
            }
        });
        Map<String, String> missing = new LinkedHashMap<>();
        english.forEach((ns, texts) -> {
            if (!isAboutCobblemon(ns, texts)) {
                return;
            }
            texts.forEach((key, text) -> {
                if (!translated.containsKey(key) && hasWords(text)) {
                    missing.put(key, text);
                }
            });
        });
        return missing;
    }

    static boolean isAboutCobblemon(String namespace, Map<String, String> texts) {
        if (namespace.equals("minecraft") || namespace.equals(CobbleRuToggle.MOD_ID)) {
            return false;
        }
        return ABOUT_COBBLEMON.matcher(namespace).find()
                || texts.values().stream().anyMatch(text -> ABOUT_COBBLEMON.matcher(text).find());
    }

    /** Whether there is anything to translate besides signs, numbers and placeholders. */
    static boolean hasWords(String text) {
        return WORD.matcher(FORMATTING.matcher(text).replaceAll(" ")).find();
    }

    static String toJson(Map<String, String> texts) {
        return new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create().toJson(texts);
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
                            map.put(ns, parseStrings(in, key -> true));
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

    /** Finds the {@code assets/<ns>/lang} folders of every loaded mod. */
    private static Map<String, List<Path>> langFolders() {
        if (langFolders != null) {
            return langFolders;
        }
        Map<String, List<Path>> map = new LinkedHashMap<>();
        for (Path assets : Platform.get().modAssetDirectories()) {
            try (Stream<Path> dirs = Files.list(assets)) {
                for (Path dir : (Iterable<Path>) dirs::iterator) {
                    Path lang = dir.resolve("lang");
                    if (!Files.isDirectory(lang)) {
                        continue;
                    }
                    String ns = dir.getFileName().toString();
                    if (ns.endsWith("/")) {
                        ns = ns.substring(0, ns.length() - 1);
                    }
                    if (ResourceLocation.isValidNamespace(ns)) {
                        map.computeIfAbsent(ns, k -> new ArrayList<>()).add(lang);
                    }
                }
            } catch (IOException e) {
                CobbleRuToggle.LOGGER.warn("Cannot list {}: {}", assets, e.toString());
            }
        }
        langFolders = map;
        return map;
    }

    /** Switchable names of every installed mod in one language, read once. */
    private static Map<String, Map<String, String>> names(String language) {
        return NAMES.computeIfAbsent(language, code -> {
            Map<String, Map<String, String>> map = new LinkedHashMap<>();
            langFolders().forEach((ns, folders) -> {
                for (Path folder : folders) {
                    Map<String, String> all = readFile(folder.resolve(code + ".json"), key -> KeyRules.categoryOf(key) != null);
                    if (!all.isEmpty()) {
                        map.computeIfAbsent(ns, k -> new LinkedHashMap<>()).putAll(all);
                    }
                }
            });
            return map;
        });
    }

    /** A language file of a mod; empty if there is none or it cannot be read. */
    private static Map<String, String> readFile(Path file, Predicate<String> keys) {
        if (!Files.isRegularFile(file)) {
            return Map.of();
        }
        try (InputStream in = Files.newInputStream(file)) {
            return parseStrings(in, keys);
        } catch (IOException | RuntimeException e) {
            CobbleRuToggle.LOGGER.warn("Cannot read {}: {}", file, e.toString());
            return Map.of();
        }
    }

    /** Reads a flat JSON object of strings (UTF-8, optional BOM) and keeps the wanted keys. */
    static Map<String, String> parseStrings(InputStream in, Predicate<String> keys) throws IOException {
        byte[] bytes = in.readAllBytes();
        int offset = bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF ? 3 : 0;
        Map<String, String> out = new LinkedHashMap<>();
        try (Reader r = new InputStreamReader(new java.io.ByteArrayInputStream(bytes, offset, bytes.length - offset), StandardCharsets.UTF_8)) {
            JsonObject obj = JsonParser.parseReader(r).getAsJsonObject();
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                if (!e.getValue().isJsonPrimitive()) {
                    continue;
                }
                if (!keys.test(e.getKey())) {
                    continue;
                }
                out.put(e.getKey(), e.getValue().getAsString());
            }
        }
        return out;
    }
}
