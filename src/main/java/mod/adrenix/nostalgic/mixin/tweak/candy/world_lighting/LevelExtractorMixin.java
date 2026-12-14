package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import mod.adrenix.nostalgic.helper.candy.light.LightingHelper;
import mod.adrenix.nostalgic.util.ModTracker;
import mod.adrenix.nostalgic.util.common.data.Pair;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.CompiledSectionMesh;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin
{
    /* Shadows */

    @Shadow @Final private LevelRenderer levelRenderer;

    /**
     * Applies world relighting to all rendered chunks when needed. The 2.x mixin hooked {@code LevelRenderer#allChanged}
     * and walked the view area sections; 26.3 moved the level rebuild trigger to the level extractor, so the same view
     * area sections are queued from there.
     */
    @Inject(
        method = "allChanged",
        at = @At("HEAD")
    )
    private void nt_world_lighting$onAllChanged(CallbackInfo callback)
    {
        if (!LightingHelper.RELIGHT_ALL_CHUNKS.get() || ModTracker.SODIUM.isInstalled())
            return;

        ViewArea viewArea = this.levelRenderer.viewArea();

        if (viewArea == null)
            return;

        for (SectionRenderDispatcher.RenderSection renderSection : ((ViewAreaAccessor) viewArea).nt_world_lighting$getSections())
        {
            if (!(renderSection.getSectionMesh() instanceof CompiledSectionMesh mesh) || !mesh.hasRenderableLayers())
                continue;

            long packedPos = SectionPos.of(renderSection.getSectionNode()).chunk().pack();
            LightingHelper.PACKED_RELIGHT_QUEUE.add(new Pair<>(packedPos, (byte) 1));
        }

        LightingHelper.RELIGHT_ALL_CHUNKS.disable();
    }
}
