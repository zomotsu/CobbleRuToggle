package dev.cobblerutoggle;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Decides which language keys are <i>names</i> of a switchable category. Descriptions
 * ({@code .desc}, {@code .tooltip*}), move categories and UI keys never match.
 * Pure Java: no Minecraft classes, so it is unit tested without the game.
 */
public final class KeyRules {
    private static final Pattern SPECIES = Pattern.compile("^cobblemon\\.species\\.([^.]+)\\.name$");
    private static final Pattern MOVE = Pattern.compile("^cobblemon\\.move\\.([^.]+)$");
    private static final Pattern ABILITY = Pattern.compile("^cobblemon\\.ability\\.([^.]+)$");
    /** Natures and the mints named after them. */
    private static final Pattern NATURE = Pattern.compile("^(cobblemon\\.nature\\.[a-z_]+|item\\.cobblemon\\.[a-z]+_mint)$");
    private static final Pattern ITEM = Pattern.compile("^item\\.(cobblemon|mega_showdown|zamega)\\.([^.]+)$");

    /** Ids under {@code cobblemon.move.*} that are UI labels, not moves ({@code cobblemon.move.category.physical}). */
    private static final Set<String> NOT_MOVES = Set.of("category");

    /** Held and battle items of Cobblemon that appear in Smogon builds (berries, gems, plates, orbs, drives, memories are matched by suffix). */
    private static final Set<String> COBBLEMON_ITEMS = Set.of(
            "absorb_bulb", "air_balloon", "assault_vest", "ability_shield", "auspicious_armor", "malicious_armor",
            "binding_band", "black_belt", "black_glasses", "black_sludge", "blunder_policy", "bright_powder",
            "cell_battery", "charcoal_stick", "choice_band", "choice_scarf", "choice_specs", "cleanse_tag",
            "clear_amulet", "covert_cloak", "damp_rock", "destiny_knot", "dragon_fang", "eject_button",
            "eject_pack", "everstone", "eviolite", "expert_belt", "fairy_feather", "float_stone", "focus_band",
            "focus_sash", "grip_claw", "hard_stone", "heat_rock", "heavy_duty_boots", "icy_rock", "kings_rock",
            "lagging_tail", "leftovers", "life_orb", "light_clay", "loaded_dice", "luminous_moss", "magnet",
            "mental_herb", "metal_coat", "metal_powder", "metronome", "mirror_herb", "muscle_band", "mystic_water",
            "never_melt_ice", "poison_barb", "power_anklet", "power_band", "power_belt", "power_bracer",
            "power_herb", "power_lens", "power_weight", "protective_pads", "punching_glove", "quick_claw",
            "quick_powder", "razor_claw", "razor_fang", "red_card", "ring_target", "rocky_helmet", "room_service",
            "safety_goggles", "scope_lens", "sharp_beak", "shed_shell", "shell_bell", "silk_scarf", "silver_powder",
            "smooth_rock", "soft_sand", "soothe_bell", "spell_tag", "sticky_barb", "terrain_extender",
            "throat_spray", "twisted_spoon", "utility_umbrella", "weakness_policy", "white_herb", "wide_lens",
            "wise_glasses", "zoom_lens");

    /** Ids ending with these are held items in Cobblemon ({@code oran_berry}, {@code fire_gem}, {@code life_orb}). */
    private static final String[] COBBLEMON_SUFFIXES = {"_berry", "_gem", "_plate", "_orb", "_drive", "_memory"};
    /** Berries with a {@code _berry} suffix that are not berries of the battle system. */
    private static final Set<String> COBBLEMON_SUFFIX_EXCLUDED = Set.of("candied_berry");

    /** Non-suffix held items of Mega Showdown. */
    private static final Set<String> MEGA_SHOWDOWN_ITEMS = Set.of(
            "adamant_crystal", "adamant_orb", "adrenaline_orb", "blue_orb", "red_orb", "booster_energy",
            "cornerstone_mask", "hearthflame_mask", "wellspring_mask", "griseous_core", "griseous_orb",
            "lustrous_globe", "lustrous_orb", "rusted_shield", "rusted_sword", "soul_dew");

    /** Suffixes of Mega Showdown ids: mega stones, Z crystals, plates, memories, drives. */
    private static final String[] MEGA_SHOWDOWN_SUFFIXES = {
            "ite", "ite_x", "ite_y", "ite_z", "ium_z", "_plate", "_memory", "_drive"};

    private KeyRules() {
    }

    /** Names a search may look for: the switchable ones and those of all items and blocks. */
    static boolean isSearchable(String key) {
        return key.startsWith("item.") || key.startsWith("block.") || categoryOf(key) != null;
    }

    /** Category of a translation key if it is a switchable name, otherwise {@code null}. */
    public static Category categoryOf(String key) {
        if (key == null) {
            return null;
        }
        if (SPECIES.matcher(key).matches()) {
            return Category.POKEMON;
        }
        Matcher m = MOVE.matcher(key);
        if (m.matches()) {
            return NOT_MOVES.contains(m.group(1)) ? null : Category.MOVES;
        }
        if (ABILITY.matcher(key).matches()) {
            return Category.ABILITIES;
        }
        if (NATURE.matcher(key).matches()) {
            return Category.NATURES;
        }
        m = ITEM.matcher(key);
        if (m.matches() && isBattleItem(m.group(1), m.group(2))) {
            return Category.ITEMS;
        }
        return null;
    }

    /** Whether the item {@code item.<namespace>.<id>} is a held or battle item. */
    public static boolean isBattleItem(String namespace, String id) {
        switch (namespace) {
            case "cobblemon":
                if (COBBLEMON_ITEMS.contains(id)) {
                    return true;
                }
                if (COBBLEMON_SUFFIX_EXCLUDED.contains(id)) {
                    return false;
                }
                return endsWithAny(id, COBBLEMON_SUFFIXES);
            case "mega_showdown":
                return MEGA_SHOWDOWN_ITEMS.contains(id) || endsWithAny(id, MEGA_SHOWDOWN_SUFFIXES);
            case "zamega":
                return true; // addon mega stones
            default:
                return false;
        }
    }

    private static boolean endsWithAny(String id, String[] suffixes) {
        for (String s : suffixes) {
            if (id.endsWith(s)) {
                return true;
            }
        }
        return false;
    }
}
