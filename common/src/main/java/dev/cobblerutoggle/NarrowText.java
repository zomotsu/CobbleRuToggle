package dev.cobblerutoggle;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

/**
 * Draws both names where Cobblemon has little room: in one line if they fit, else in two small lines. Where the text
 * already has the smallest size, only the name in the game language is left.
 */
public final class NarrowText {
    /** Bit of Kotlin's default-argument mask: the scale is not given, 1 is used. */
    private static final int DEFAULT_SCALE = 1 << 5;
    private static final float SMALL = 0.5F;

    /** The gender sign that Cobblemon draws right after a name has to move with the end of that name. */
    private static float nameEnd;
    private static float nameY;
    private static float moved;

    private NarrowText() {
    }

    /**
     * Stands in for Cobblemon's {@code drawScaledText$default}.
     *
     * @param room      width for text of normal size
     * @param smallRoom width for text that is small already, before scaling
     */
    public static void draw(int room, int smallRoom, GuiGraphics graphics, ResourceLocation font, MutableComponent text, Number x, Number y,
                            float scale, Number opacity, int maxWidth, int colour, boolean centered, boolean shadow,
                            Integer mouseX, Integer mouseY, int defaults, Object marker, Operation<Void> draw) {
        NamePair pair = NamePair.of(text);
        if (pair == null) {
            boolean follows = moved > 0 && y.floatValue() == nameY && Math.abs(x.floatValue() - nameEnd) <= 2F;
            Number at = follows ? (Number) (x.floatValue() - moved) : x;
            moved = 0;
            draw.call(graphics, font, text, at, y, scale, opacity, maxWidth, colour, centered, shadow, mouseX, mouseY, defaults, marker);
            return;
        }
        moved = 0;
        boolean small = (defaults & DEFAULT_SCALE) == 0 && scale < 1F;
        Font renderer = Minecraft.getInstance().font;
        int width = renderer.width(font == null ? text : text.copy().withStyle(style -> style.withFont(font)));
        if (width <= (small ? smallRoom : room)) {
            draw.call(graphics, font, text, x, y, scale, opacity, maxWidth, colour, centered, shadow, mouseX, mouseY, defaults, marker);
            return;
        }
        MutableComponent own = NamePair.styled(pair.own(), text);
        if (small) {
            draw.call(graphics, font, own, x, y, scale, opacity, maxWidth, colour, centered, shadow, mouseX, mouseY, defaults, marker);
            return;
        }
        // The large bold font loses parts of its letters at half size, the normal one does not.
        own = own.withStyle(style -> style.withBold(false));
        MutableComponent english = NamePair.styled(pair.english(), text).withStyle(style -> style.withBold(false));
        int given = defaults & ~DEFAULT_SCALE;
        draw.call(graphics, null, own, x, y, SMALL, opacity, maxWidth, colour, centered, shadow, mouseX, mouseY, given, marker);
        draw.call(graphics, null, english, x, y.floatValue() + 5F, SMALL, opacity, maxWidth, colour, centered, shadow, mouseX, mouseY, given, marker);
        nameEnd = x.floatValue() + width;
        nameY = y.floatValue();
        moved = width - Math.max(renderer.width(own), renderer.width(english)) * SMALL;
    }
}
