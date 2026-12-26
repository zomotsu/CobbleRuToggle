package dev.cobblerutoggle.mixin.cobblemon;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.cobblerutoggle.SearchText;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Search in the PC and the Pokédex finds Pokémon, moves and abilities by their names in both languages. Optional. */
@Pseudo
@Mixin(targets = {
        "com.cobblemon.mod.common.api.pokedex.filter.SearchFilter",
        "com.cobblemon.mod.common.api.storage.pc.search.Search$Companion"
}, remap = false)
abstract class SearchMixin {
    // The comparisons are in lambdas and local functions, whose names are up to the Kotlin compiler.
    @ModifyExpressionValue(method = "*", require = 0, at = {
            @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/pokemon/Species;getTranslatedName"),
            @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/pokemon/Pokemon;getDisplayName$default"),
            @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/api/moves/MoveTemplate;getDisplayName"),
            @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/util/MiscUtilsKt;asTranslated")
    })
    private static MutableComponent cobblerutoggle$searchBothNames(MutableComponent shown) {
        return SearchText.of(shown);
    }
}
