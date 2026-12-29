package dev.cobblerutoggle;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NameMergerTest {
    private static final String MON = "cobblemon.species.charizard.name";
    private static final String MOVE = "cobblemon.move.tackle";
    private static final Map<String, String> ENGLISH = Map.of(MON, "Charizard", MOVE, "Tackle");

    private static Map<String, String> merge(Map<String, String> base, Map<String, String> own, Lang pokemon) {
        return NameMerger.merge(base, own, ENGLISH, Map.of(), Map.of(Category.POKEMON, pokemon));
    }

    @Test
    void bundledTranslation() {
        Map<String, String> ru = Map.of(MON, "Чаризард", MOVE, "Таран");
        assertEquals(ru, merge(ru, Map.of(), Lang.NATIVE));
        assertEquals(Map.of(MON, "Charizard", MOVE, "Таран"), merge(ru, Map.of(), Lang.EN));
        assertEquals("Чаризард (Charizard)", merge(ru, Map.of(), Lang.BOTH).get(MON));
    }

    @Test
    void otherLanguagesOnlyGetSwitchedNames() {
        Map<String, String> german = Map.of(MON, "Glurak", MOVE, "Tackle");
        assertEquals(Map.of(), merge(Map.of(), german, Lang.NATIVE));
        assertEquals(Map.of(MON, "Charizard"), merge(Map.of(), german, Lang.EN));
        assertEquals(Map.of(MON, "Glurak (Charizard)"), merge(Map.of(), german, Lang.BOTH));
    }

    @Test
    void sameOrMissingNameIsNotDoubled() {
        assertEquals("Charizard", NameMerger.both("Charizard", "Charizard"));
        assertEquals("Charizard", NameMerger.both(null, "Charizard"));
        assertEquals("Charizard", NameMerger.both(" ", "Charizard"));
    }

    @Test
    void dictionaryWinsOverEverySetting() {
        for (Lang lang : Lang.values()) {
            Map<String, String> out = NameMerger.merge(Map.of(MON, "Чаризард"), Map.of(), ENGLISH,
                    Map.of(MON, "Огнедыш", "any.other", "Текст"), Map.of(Category.POKEMON, lang));
            assertEquals("Огнедыш", out.get(MON));
            assertEquals("Текст", out.get("any.other"));
        }
    }

    @Test
    void quickSwitchGoesToEnglishAndBack() {
        Map<Category, Lang> mine = NameState.uniform(Lang.NATIVE);
        assertEquals(Lang.EN, NameState.next(null, mine));
        assertNull(NameState.next(Lang.EN, mine));
        assertEquals(Lang.EN, NameState.next(null, NameState.uniform(Lang.BOTH)));
        assertEquals(Lang.NATIVE, NameState.next(null, NameState.uniform(Lang.EN)));
        assertNull(NameState.next(Lang.NATIVE, NameState.uniform(Lang.EN)));
        assertEquals("en", NameState.message(Lang.EN, mine));
        assertEquals("native", NameState.message(null, mine));
        assertEquals("settings", NameState.message(null, NameState.uniform(Lang.BOTH)));
        assertEquals("native", NameState.message(Lang.NATIVE, NameState.uniform(Lang.EN)));
        assertEquals("en", NameState.message(null, NameState.uniform(Lang.EN)));
    }

    @Test
    void bothNamesCanBeTakenApart() {
        assertEquals(new NamePair("Чаризард", "Charizard"), NamePair.parse(NameMerger.both("Чаризард", "Charizard")));
        assertEquals(new NamePair("Чаризард (Мега)", "Charizard"), NamePair.parse(NameMerger.both("Чаризард (Мега)", "Charizard")));
        assertNull(NamePair.parse("Charizard"));
        assertNull(NamePair.parse(""));
        assertNull(NamePair.parse("Ур. 60"));
    }

    @Test
    void cutSpeciesNameIsNotANickname() {
        assertTrue(NamePair.isSpeciesName("Чаризард (Ch", "Чаризард (Charizard)"));
        assertTrue(NamePair.isSpeciesName("Чаризард", "Чаризард (Charizard)"));
        assertTrue(NamePair.isSpeciesName("Железные Кол", "Железные Колючки"));
        assertFalse(NamePair.isSpeciesName("Чар", "Чаризард (Charizard)"));
        assertFalse(NamePair.isSpeciesName("Мой дракон", "Чаризард"));
    }

    @Test
    void englishGameWithJapaneseNames() {
        Map<String, String> english = Map.of(MON, "Charizard", MOVE, "Tackle");
        Map<String, String> japanese = Map.of(MON, "リザードン");
        assertEquals(Map.of(), NameMerger.merge(Map.of(), english, japanese, Map.of(), NameState.uniform(Lang.NATIVE)));
        // Tackle has no Japanese name here and stays as it is.
        assertEquals(Map.of(MON, "リザードン"), NameMerger.merge(Map.of(), english, japanese, Map.of(), NameState.uniform(Lang.EN)));
        Map<String, String> both = NameMerger.merge(Map.of(), english, japanese, Map.of(), NameState.uniform(Lang.BOTH));
        assertEquals(Map.of(MON, "Charizard (リザードン)"), both);
        assertEquals(new NamePair("Charizard", "リザードン"), NamePair.parse(both.get(MON)));
    }

    @Test
    void secondLanguageIsNeverTheOneOfTheGame() {
        assertEquals("en_us", SecondLanguage.resolve("auto", "ru_ru"));
        assertEquals("ja_jp", SecondLanguage.resolve("auto", "en_us"));
        assertEquals("ja_jp", SecondLanguage.resolve("auto", "en_gb"));
        assertEquals("fr_fr", SecondLanguage.resolve("fr_fr", "en_us"));
        assertEquals("fr_fr", SecondLanguage.resolve("fr_fr", "ru_ru"));
        assertEquals("en_us", SecondLanguage.resolve("fr_fr", "fr_fr"));
        assertEquals("ja_jp", SecondLanguage.resolve("en_us", "en_us"));
        assertEquals("ja_jp", SecondLanguage.resolve("en_us", "en_gb"));
        assertEquals("en_us", SecondLanguage.resolve("ja_jp", "ja_jp"));
        assertEquals("en_us", SecondLanguage.resolve("../secret", "de_de"));
    }
}
