package dev.cobblerutoggle.mixin;

import com.google.common.collect.ImmutableSet;
import dev.cobblerutoggle.TogglePackEvents;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/**
 * Adds the virtual language pack to the client resource packs: the repository that has the vanilla client pack
 * source (NeoForge does the same through AddPackFindersEvent).
 */
@Mixin(PackRepository.class)
abstract class PackRepositoryMixin {
    @Shadow
    @Final
    @Mutable
    private Set<RepositorySource> sources;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void cobblerutoggle$addVirtualPack(RepositorySource[] given, CallbackInfo ci) {
        if (sources.stream().noneMatch(source -> source instanceof ClientPackSource)) {
            return;
        }
        Pack pack = TogglePackEvents.createPack();
        if (pack != null) {
            sources = ImmutableSet.<RepositorySource>builder().addAll(sources)
                    .add(consumer -> consumer.accept(pack)).build();
        }
    }
}
