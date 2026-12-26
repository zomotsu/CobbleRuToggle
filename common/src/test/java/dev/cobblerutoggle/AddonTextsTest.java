package dev.cobblerutoggle;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddonTextsTest {
    /** Everything the game accepts after a percent sign; any other text would be shown raw, with its placeholders. */
    private static final Pattern FORMAT = Pattern.compile("%(?:%|(?:\\d+\\$)?[\\d.]*[sdf])");

    @Test
    void naturesAndTheirMintsAreOneCategory() {
        assertEquals(Category.NATURES, KeyRules.categoryOf("cobblemon.nature.adamant"));
        assertEquals(Category.NATURES, KeyRules.categoryOf("item.cobblemon.adamant_mint"));
        assertNull(KeyRules.categoryOf("block.cobblemon.red_mint"));
        assertNull(KeyRules.categoryOf("cobblemon.ui.info.nature"));
        assertEquals(Category.MOVES, KeyRules.categoryOf("cobblemon.move.naturepower"));
    }

    @Test
    void searchTextHasEveryNameOnItsOwnLine() {
        assertEquals("Charizard\nCharizard\nЧаризард", SearchText.join("Charizard", List.of("Charizard", "Чаризард")));
        String text = SearchText.join("Огнемёт", List.of("Flamethrower", "Огнемёт"));
        assertTrue(text.contains("Огнемёт") && text.contains("Огнемет") && text.contains("Flamethrower"));
    }

    @Test
    void itemsAreSearchedByBothNamesAndWithoutYo() {
        assertEquals(List.of("Flame Orb", "Огнешар"), SearchText.spellings(List.of("Flame Orb", "Огнешар")));
        assertEquals(List.of("Honey", "Мёд", "Мед"), SearchText.spellings(List.of("Honey", "Мёд")));
        assertEquals(List.of("Poké Ball", "Poke Ball", "Йогурт"), SearchText.spellings(List.of("Poké Ball", "Йогурт")));
        assertTrue(KeyRules.isSearchable("item.cobblemon.poke_ball"));
        assertTrue(KeyRules.isSearchable("block.minecraft.stone"));
        assertTrue(KeyRules.isSearchable("cobblemon.move.tackle"));
        assertFalse(KeyRules.isSearchable("cobblemon.move.tackle.desc"));
    }

    @Test
    void untranslatedListTakesOnlyTextsOfAddonsWithWords() {
        assertTrue(LangRepository.isAboutCobblemon("cobbleloots", Map.of("a", "Catch a Pokémon!")));
        assertTrue(LangRepository.isAboutCobblemon("cobblemon_quests", Map.of("a", "Quest")));
        assertFalse(LangRepository.isAboutCobblemon("create", Map.of("a", "Cogwheel")));
        assertFalse(LangRepository.isAboutCobblemon("minecraft", Map.of("a", "Pokémon")));
        assertTrue(LangRepository.hasWords("§aLevel %1$s"));
        assertFalse(LangRepository.hasWords("§a%1$s: %2$s%%"));
        assertFalse(LangRepository.hasWords("<color value=#AAAAAA>%s</color>"));
        assertFalse(LangRepository.hasWords("+3"));
    }

    @Test
    void placeholdersOfEveryBundledTextAreValid() throws IOException {
        StringBuilder wrong = new StringBuilder();
        for (String ns : read("index.txt").split("\\R")) {
            try (InputStream in = AddonTextsTest.class.getResourceAsStream("/cobblerutoggle/ru/" + ns + ".json")) {
                LangRepository.parseStrings(in, key -> true).forEach((key, text) -> {
                    Matcher rest = FORMAT.matcher(text);
                    // A lone percent sign is fine in texts without placeholders: the game shows those as they are.
                    if (rest.replaceAll("").contains("%") && FORMAT.matcher(text).find()) {
                        wrong.append(ns).append(' ').append(key).append(": ").append(text).append('\n');
                    }
                });
            }
        }
        assertEquals("", wrong.toString());
    }

    private static String read(String name) throws IOException {
        try (InputStream in = AddonTextsTest.class.getResourceAsStream("/cobblerutoggle/ru/" + name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
        }
    }
}
