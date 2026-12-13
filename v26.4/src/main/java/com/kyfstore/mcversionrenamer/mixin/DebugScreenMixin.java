package com.kyfstore.mcversionrenamer.mixin;

import com.kyfstore.mcversionrenamer.util.MCVersionRenamerPublicData;
import net.minecraft.client.gui.components.debug.DebugEntryVersion;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugEntryVersion.class)
public class DebugScreenMixin {

    @Inject(method = "display", at = @At("HEAD"), cancellable = true)
    private void replaceGameVersionEntry(
            DebugScreenDisplayer lines,
            @Nullable Level level,
            @Nullable LevelChunk clientChunk,
            @Nullable LevelChunk serverChunk,
            CallbackInfo ci
    ) {
        lines.addPriorityLine(MCVersionRenamerPublicData.f3Text);
        ci.cancel();
    }
}
