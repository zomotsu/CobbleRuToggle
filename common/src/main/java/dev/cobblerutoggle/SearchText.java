package dev.cobblerutoggle;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;

import java.text.Normalizer;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** What searches compare the typed text with: the name in every known language, whichever of them is shown. */
public final class SearchText {
    private static final Pattern LATIN_ACCENTS = Pattern.compile("(?<=\\p{IsLatin})\\p{M}+");

    private SearchText() {
    }

    /** The shown name followed by its other names; the same component if it is a nickname or any other text. */
    public static MutableComponent of(MutableComponent shown) {
        String language = TogglePackEvents.selectedLanguage();
        if (!(shown.getContents() instanceof TranslatableContents contents) || !enabled(language)) {
            return shown;
        }
        List<String> names = LangRepository.names(language, contents.getKey());
        return names.isEmpty() ? shown : Component.literal(join(shown.getString(), names));
    }

    /** Both names of an item, to be added to what a search already knows about it; nothing of it is ever displayed. */
    public static List<String> ofItem(ItemStack stack) {
        String language = TogglePackEvents.selectedLanguage();
        if (stack.isEmpty() || !enabled(language)) {
            return List.of();
        }
        return spellings(LangRepository.names(language, stack.getDescriptionId()));
    }

    /** The names as written and as most people type them. */
    static List<String> spellings(List<String> names) {
        return names.stream().flatMap(name -> Stream.of(name, simple(name))).distinct().toList();
    }

    private static boolean enabled(String language) {
        return LangRepository.supports(language) && ToggleConfig.searchBoth();
    }

    /** With "е" for "ё" and Latin letters without accents: "Poke Ball" for "Poké Ball". */
    private static String simple(String text) {
        String latin = LATIN_ACCENTS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD)).replaceAll("");
        return Normalizer.normalize(latin, Normalizer.Form.NFC).replace('ё', 'е').replace('Ё', 'Е');
    }

    /** One name per line, so that a search never matches across two of them; also spelled as most people type them. */
    static String join(String shown, List<String> names) {
        String all = shown + "\n" + String.join("\n", names);
        String plain = simple(all);
        return plain.equals(all) ? all : all + "\n" + plain;
    }
}
