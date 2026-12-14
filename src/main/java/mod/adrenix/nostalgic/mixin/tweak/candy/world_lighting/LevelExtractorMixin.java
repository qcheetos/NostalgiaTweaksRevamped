package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import mod.adrenix.nostalgic.helper.candy.light.LightingHelper;
import mod.adrenix.nostalgic.util.ModTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin
{
    /**
     * Applies world relighting to all chunks when needed. The 2.x mixin hooked {@code LevelRenderer#allChanged}; 26.3
     * moved the level rebuild trigger to the level extractor, so the queue is filled there instead.
     */
    @Inject(
        method = "allChanged",
        at = @At("HEAD")
    )
    private void nt_world_lighting$onAllChanged(CallbackInfo callback)
    {
        if (!LightingHelper.RELIGHT_ALL_CHUNKS.get() || ModTracker.SODIUM.isInstalled())
            return;

        ClientLevel level = Minecraft.getInstance().level;

        if (level == null)
            return;

        LightingHelper.enqueueAllChunks(level, (byte) 1);
        LightingHelper.RELIGHT_ALL_CHUNKS.disable();
    }
}
