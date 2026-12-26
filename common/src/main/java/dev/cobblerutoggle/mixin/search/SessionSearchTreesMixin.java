package dev.cobblerutoggle.mixin.search;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cobblerutoggle.SearchText;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;
import java.util.stream.Stream;

/** The creative inventory and the recipe book index the lines of each item's tooltip: here its names in both languages join them. */
@Mixin(SessionSearchTrees.class)
abstract class SessionSearchTreesMixin {
    @WrapMethod(method = "getTooltipLines", require = 0)
    private static Stream<String> cobblerutoggle$addBothNames(Stream<ItemStack> items, Item.TooltipContext context,
                                                             TooltipFlag flag, Operation<Stream<String>> original) {
        List<ItemStack> stacks = items.toList();
        return Stream.concat(original.call(stacks.stream(), context, flag),
                stacks.stream().flatMap(stack -> SearchText.ofItem(stack).stream()));
    }
}
