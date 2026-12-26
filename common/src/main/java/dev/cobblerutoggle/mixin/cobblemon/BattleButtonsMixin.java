package dev.cobblerutoggle.mixin.cobblemon;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cobblerutoggle.NarrowText;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Buttons of a battle: moves, Pokémon to switch to, targets. Optional: if Cobblemon changes this, it draws the names its own way. */
@Pseudo
@Mixin(targets = {
        "com.cobblemon.mod.common.client.gui.battle.subscreen.BattleMoveSelection$MoveTile",
        "com.cobblemon.mod.common.client.gui.battle.subscreen.BattleSwitchPokemonSelection$SwitchTile",
        "com.cobblemon.mod.common.client.gui.battle.subscreen.BattleTargetSelection$TargetTile"
}, remap = false)
abstract class BattleButtonsMixin {
    @WrapOperation(method = {"render"}, require = 0, at = @At(value = "INVOKE",
            target = "Lcom/cobblemon/mod/common/client/render/RenderHelperKt;drawScaledText$default"))
    private void cobblerutoggle$fitBothNames(GuiGraphics graphics, ResourceLocation font, MutableComponent text, Number x, Number y,
                                             float scale, Number opacity, int maxWidth, int colour, boolean centered, boolean shadow,
                                             Integer mouseX, Integer mouseY, int defaults, Object marker, Operation<Void> draw) {
        NarrowText.draw(62, 0, graphics, font, text, x, y, scale, opacity, maxWidth, colour, centered, shadow, mouseX, mouseY, defaults, marker, draw);
    }
}
