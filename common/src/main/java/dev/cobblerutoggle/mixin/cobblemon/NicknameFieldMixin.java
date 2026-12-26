package dev.cobblerutoggle.mixin.cobblemon;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.cobblerutoggle.NamePair;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The name in the summary is a field for a nickname, cut to 12 letters. Clicking a longer species name and leaving the
 * field would save the cut name as a nickname for good, so such a value counts as "no nickname".
 */
@Pseudo
@Mixin(targets = "com.cobblemon.mod.common.client.gui.summary.widgets.NicknameEntryWidget", remap = false)
abstract class NicknameFieldMixin {
    /** Name of the species, set before the field gets its text. */
    @Shadow
    private String pokemonName;

    @ModifyExpressionValue(method = "setSelectedPokemon", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/cobblemon/mod/common/pokemon/Pokemon;getDisplayName$default"))
    private MutableComponent cobblerutoggle$oneName(MutableComponent shown) {
        NamePair pair = shown.getString().equals(pokemonName) ? NamePair.of(shown) : null;
        return pair == null ? shown : NamePair.styled(pair.own(), shown);
    }

    @ModifyVariable(method = "updateNickname", require = 0, argsOnly = true, at = @At("HEAD"))
    private String cobblerutoggle$keepSpeciesName(String typed) {
        return NamePair.isSpeciesName(typed, pokemonName) ? pokemonName : typed;
    }
}
