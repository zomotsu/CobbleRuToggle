package dev.cobblerutoggle;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Client config: one RU/EN switch per category. */
public final class ToggleConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.EnumValue<Lang> POKEMON = define("pokemon");
    private static final ModConfigSpec.EnumValue<Lang> MOVES = define("moves");
    private static final ModConfigSpec.EnumValue<Lang> ABILITIES = define("abilities");
    private static final ModConfigSpec.EnumValue<Lang> ITEMS = define("items");

    public static final ModConfigSpec SPEC = BUILDER.build();

    private ToggleConfig() {
    }

    private static ModConfigSpec.EnumValue<Lang> define(String name) {
        return BUILDER.translation(CobbleRuToggle.MOD_ID + ".configuration." + name).defineEnum(name, Lang.RU);
    }

    /** Current value of a category; RU while the config is not loaded yet. */
    public static Lang get(Category category) {
        try {
            return switch (category) {
                case POKEMON -> POKEMON.get();
                case MOVES -> MOVES.get();
                case ABILITIES -> ABILITIES.get();
                case ITEMS -> ITEMS.get();
            };
        } catch (IllegalStateException notLoaded) {
            return Lang.RU;
        }
    }
}
