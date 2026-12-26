package dev.cobblerutoggle;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Both names of something, taken apart again: narrow places of Cobblemon's screens have no room for them in one line. */
public record NamePair(String own, String english) {
    private static final int NICKNAME_LENGTH = 12;

    /** The two names in a text made by {@link NameMerger#both}; null for any other text or while no category shows both. */
    public static NamePair of(Component text) {
        return QuickSwitch.current().containsValue(Lang.BOTH) ? parse(text.getString()) : null;
    }

    /** Whether a text of Cobblemon's nickname field is only the species name, or one half of it, possibly cut to the field's length. */
    public static boolean isSpeciesName(String typed, String species) {
        if (typed.equals(species) || isCut(typed, species)) {
            return true;
        }
        NamePair pair = parse(species);
        return pair != null && (typed.equals(pair.own()) || isCut(typed, pair.own()));
    }

    private static boolean isCut(String typed, String name) {
        return name.length() > NICKNAME_LENGTH && typed.equals(name.substring(0, NICKNAME_LENGTH).trim());
    }

    static NamePair parse(String text) {
        int open = text.lastIndexOf(" (");
        if (open <= 0 || !text.endsWith(")")) {
            return null;
        }
        return new NamePair(text.substring(0, open), text.substring(open + 2, text.length() - 1));
    }

    /** One of the names, looking like the text it came from. */
    public static MutableComponent styled(String name, Component like) {
        return Component.literal(name).withStyle(like.getStyle());
    }
}
