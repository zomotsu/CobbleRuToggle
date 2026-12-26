package dev.cobblerutoggle.mixin.search;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.cobblerutoggle.SearchText;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * JEI finds items by their names in both languages. Not done with JEI's own aliases on purpose: JEI prints those in the
 * tooltip of every item. Optional: without JEI, or with one that works differently, nothing changes.
 */
@Pseudo
@Mixin(targets = "mezz.jei.gui.ingredients.ListElementInfo", remap = false)
abstract class JeiListElementInfoMixin {
    @Unique
    private List<String> cobblerutoggle$names;

    @Shadow
    public abstract ITypedIngredient<?> getTypedIngredient();

    // JEI sorts by the first name, so the added ones go last. It asks for the names many times: once is enough to look.
    @ModifyReturnValue(method = "getNames", at = @At("RETURN"), require = 0)
    private List<String> cobblerutoggle$addBothNames(List<String> shown) {
        if (cobblerutoggle$names == null) {
            cobblerutoggle$names = getTypedIngredient().getIngredient() instanceof ItemStack stack
                    ? Stream.concat(shown.stream(), SearchText.ofItem(stack).stream().map(name -> name.toLowerCase(Locale.ROOT))).distinct().toList()
                    : shown;
        }
        return cobblerutoggle$names;
    }
}
