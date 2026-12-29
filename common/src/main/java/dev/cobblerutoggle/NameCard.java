package dev.cobblerutoggle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The panel beside the settings: the card of a Pokemon with every name in the chosen language, and under it the text
 * about the row under the pointer. A click brings the next Pokemon. Client only.
 */
final class NameCard extends AbstractButton {
    static final int ACCENT = 0xFF8FC7FF;
    private static final int LINE = 10;
    private static final int CARD = 108;

    private record Sample(String species, String move, String ability, String item, String nature) {
        String key(Category category) {
            return switch (category) {
                case POKEMON -> "cobblemon.species." + species + ".name";
                case MOVES -> "cobblemon.move." + move;
                case ABILITIES -> "cobblemon.ability." + ability;
                case ITEMS -> "item.cobblemon." + item;
                case NATURES -> "cobblemon.nature." + nature;
            };
        }
    }

    private static final List<Sample> SAMPLES = List.of(
            new Sample("charizard", "flamethrower", "blaze", "leftovers", "adamant"),
            new Sample("gengar", "shadowball", "cursedbody", "choice_specs", "timid"),
            new Sample("lucario", "aurasphere", "innerfocus", "life_orb", "jolly"),
            new Sample("eevee", "quickattack", "adaptability", "eviolite", "modest"));

    /** The icon and the short word before a name. */
    record Line(Category category, ItemStack icon, Component word) {
    }

    interface Names {
        String of(String key, Lang lang);
    }

    private final Names names;
    private final List<Line> lines;
    private final Component nothing;
    private int sample;
    private Component about;
    private boolean fits = true;

    NameCard(Names names, List<Line> lines, Component title, Component nothing) {
        super(0, 0, 0, 0, title);
        this.names = names;
        this.lines = lines;
        this.nothing = nothing;
    }

    /** Keeps the last text when the pointer leaves the rows. */
    void tell(Component text) {
        if (text != null) {
            about = text;
        }
    }

    /** Whether the whole text is on the panel; if not, the buttons keep their tooltips. */
    boolean fits() {
        return fits;
    }

    @Override
    public void onPress() {
        sample = (sample + 1) % SAMPLES.size();
    }

    @Override
    protected boolean clicked(double x, double y) {
        return super.clicked(x, y) && y < getY() + CARD;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        int x = getX();
        int y = getY();
        boolean over = isHovered() && mouseY < y + CARD || isFocused();
        g.fillGradient(x, y, x + width, y + CARD, 0xB01E3A5C, 0xB0101C30);
        g.fill(x, y, x + width, y + 20, 0x804B8FD0);
        g.renderOutline(x, y, width, CARD, over ? 0xFFFFFFFF : ACCENT & 0xFFFFFF | 0x90000000);
        Sample shown = SAMPLES.get(sample);
        int top = y + 2;
        for (Line line : lines) {
            boolean title = line.category == Category.POKEMON;
            g.renderItem(line.icon, x + 4, top);
            String name = names.of(shown.key(line.category), ToggleConfig.get(line.category));
            int left = x + 24;
            int room = width - 28;
            if (!title) {
                g.drawString(font, line.word, left, top - 1, 0xFF8FA6C4);
            }
            // A name in both languages may be long: smaller letters rather than a cut.
            float scale = Math.min(1F, room / (float) Math.max(1, font.width(name)));
            g.pose().pushPose();
            g.pose().translate(left, top + (title ? 4 : 8), 0F);
            g.pose().scale(scale, scale, 1F);
            g.drawString(font, name, 0, 0, title ? 0xFFFFFFFF : 0xFFE8F1FF);
            g.pose().popPose();
            top += title ? 22 : 21;
        }

        int bottom = y + height;
        y += CARD + 6;
        if (bottom - y < 30) {
            fits = false;
            return;
        }
        g.fill(x, y, x + width, bottom, 0x70000000);
        g.renderOutline(x, y, width, bottom - y, ACCENT & 0xFFFFFF | 0x60000000);
        List<FormattedCharSequence> text = font.split(about == null ? nothing : about, width - 14);
        y += 6;
        fits = y + text.size() * LINE <= bottom - 3;
        for (FormattedCharSequence line : text) {
            if (!fits && y + 2 * LINE > bottom - 3) {
                g.drawString(font, "...", x + 7, y, 0xFFA8A8A8);
                break;
            }
            g.drawString(font, line, x + 7, y, 0xFFFFFFFF);
            y += LINE;
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
