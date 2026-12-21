package dev.cobblerutoggle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class KeyRulesTest {
    @ParameterizedTest
    @ValueSource(strings = {
            "cobblemon.species.bulbasaur.name", "cobblemon.species.abomasnow-mega.name",
            "cobblemon.species.absol-mega-z.name", "cobblemon.species.raichu-alola.name",
            "cobblemon.species.zorua-hisui.name", "cobblemon.species.wooper-paldea.name"})
    void pokemonNames(String key) {
        assertEquals(Category.POKEMON, KeyRules.categoryOf(key));
    }

    @ParameterizedTest
    @ValueSource(strings = {"cobblemon.move.tackle", "cobblemon.move.btbefuddle", "cobblemon.move.guardswap"})
    void moveNames(String key) {
        assertEquals(Category.MOVES, KeyRules.categoryOf(key));
    }

    @Test
    void abilityNames() {
        assertEquals(Category.ABILITIES, KeyRules.categoryOf("cobblemon.ability.stench"));
        assertEquals(Category.ABILITIES, KeyRules.categoryOf("cobblemon.ability.eelevate"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "item.cobblemon.leftovers", "item.cobblemon.choice_scarf", "item.cobblemon.focus_sash",
            "item.cobblemon.sitrus_berry", "item.cobblemon.fire_gem", "item.cobblemon.life_orb",
            "item.mega_showdown.charizardite_x", "item.mega_showdown.absolite_z", "item.mega_showdown.firium_z",
            "item.mega_showdown.draco_plate", "item.mega_showdown.burn_drive", "item.mega_showdown.fire_memory",
            "item.mega_showdown.adamant_orb", "item.zamega.clefablite", "item.zamega.raichunitex"})
    void battleItemNames(String key) {
        assertEquals(Category.ITEMS, KeyRules.categoryOf(key));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "cobblemon.species.bulbasaur.desc", "cobblemon.species.random", "cobblemon.species.unknown",
            "cobblemon.move.tackle.desc", "cobblemon.move.category.physical", "cobblemon.move.category.special",
            "cobblemon.move.category.status", "cobblemon.ability.stench.desc",
            "item.cobblemon.kings_rock.tooltip_1", "item.cobblemon.link_cable.tooltip",
            "item.mega_showdown.abomasite.tooltip", "tooltip.mega_showdown.abomasite.tooltip",
            "item.mega_showdown.dna_splicer.charged", "item.mega_showdown.zygarde_cube.full",
            "cobblemon.ui.pokedex.title", "cobblemon.battle.start.wild"})
    void descriptionsAndUiAreUntouched(String key) {
        assertNull(KeyRules.categoryOf(key));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "item.cobblemon.poke_ball", "item.cobblemon.ultra_ball", "item.cobblemon.fire_stone",
            "item.cobblemon.potion", "item.cobblemon.max_revive", "item.cobblemon.candied_berry",
            "item.cobblemon.berry_juice", "item.cobblemon.lava_cookie", "item.cobblemon.rare_candy",
            "item.cobblemon.hp_up", "item.cobblemon.health_feather", "item.cobblemon.timid_mint",
            "item.mega_showdown.mega_bracelet", "item.mega_showdown.z_ring", "item.mega_showdown.fire_tera_shard",
            "item.mega_showdown.tera_orb", "item.mega_showdown.keystone", "item.mega_showdown.blank_z",
            "item.mega_showdown.dynamax_band", "item.createmonballsoverhaul.something"})
    void nonBattleItemsStayRussian(String key) {
        assertNull(KeyRules.categoryOf(key));
    }

    @Test
    void nullAndEmpty() {
        assertNull(KeyRules.categoryOf(null));
        assertNull(KeyRules.categoryOf(""));
    }
}
