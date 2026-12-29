package dev.cobblerutoggle;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** The player's own translations: {@code config/cobblerutoggle/<language>.json}, the same format as any language file. */
public final class PlayerDictionary {
    private static final String README = """
            Cobblemon Dual Names: your own dictionary / свой словарь

            EN: Create a file named after your game language (es_es.json, de_de.json, ru_ru.json...) in this folder.
            Any text of the game or of any mod can be replaced. Save the file: the game picks it up by itself.
            Controls > Cobblemon Dual Names > "Save untranslated texts" writes everything of Cobblemon and its addons that has
            no translation yet to untranslated_<language>.json: copy lines from there and translate them.

            RU: Создайте в этой папке файл с именем языка игры (например, ru_ru.json).
            Можно заменить любой текст игры или любого мода. Сохраните файл: игра подхватит его сама.
            Управление > Cobblemon Dual Names > «Сохранить непереведённое» записывает всё, что в Cobblemon и его аддонах ещё
            без перевода, в untranslated_ru_ru.json: скопируйте оттуда строки и переведите.

            {
              "cobblemon.species.pikachu.name": "Пикачу",
              "cobblemon.move.thunderbolt": "Удар молнии"
            }
            """;

    private PlayerDictionary() {
    }

    static Path folder() {
        return Platform.get().configDirectory().resolve(CobbleRuToggle.MOD_ID);
    }

    /** Creates the folder with a short how-to on the first start. */
    public static void createFolder() {
        Path folder = folder();
        if (Files.exists(folder)) {
            return;
        }
        try {
            Files.createDirectories(folder);
            Files.writeString(folder.resolve("README.txt"), README, StandardCharsets.UTF_8);
        } catch (IOException e) {
            CobbleRuToggle.LOGGER.warn("Cannot create {}: {}", folder, e.toString());
        }
    }

    /** Changes whenever the file is saved; 0 when there is no file. */
    public static long stamp(String language) {
        try {
            Path file = folder().resolve(language + ".json");
            return Files.isRegularFile(file) ? Files.getLastModifiedTime(file).toMillis() * 31 + Files.size(file) : 0;
        } catch (IOException e) {
            return 0;
        }
    }

    /** The translations in the file; empty without a file, or with one that cannot be read (the reason is logged). */
    public static Map<String, String> read(String language) {
        Path file = folder().resolve(language + ".json");
        if (!Files.isRegularFile(file)) {
            return Map.of();
        }
        try (InputStream in = Files.newInputStream(file)) {
            return LangRepository.parseStrings(in, key -> true);
        } catch (IOException | RuntimeException e) {
            CobbleRuToggle.LOGGER.warn("The dictionary {} is not used, it cannot be read: {}", file, e.toString());
            return Map.of();
        }
    }
}
