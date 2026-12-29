package dev.cobblerutoggle.mixin.search;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * A reload in the world also starts the search index in the background, and tooltips there may measure text (Ponder does).
 * Such a thread could put the font set that is just being closed back into the cache of the last one used, and the next
 * new letter crashed the game: "Image is not allocated". Only the render thread uses that cache now.
 */
@Mixin(FontManager.class)
abstract class FontManagerMixin {
    @Shadow
    private FontSet getFontSetRaw(ResourceLocation id) {
        throw new AssertionError();
    }

    @WrapMethod(method = "getFontSetCached", require = 0)
    private FontSet cobblerutoggle$cacheOnRenderThreadOnly(ResourceLocation id, Operation<FontSet> original) {
        return RenderSystem.isOnRenderThread() ? original.call(id) : getFontSetRaw(id);
    }
}
