package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mod.adrenix.nostalgic.helper.candy.light.LightingHelper;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import mod.adrenix.nostalgic.tweak.config.ModTweak;
import mod.adrenix.nostalgic.util.ModTracker;
import mod.adrenix.nostalgic.util.common.data.NullableAction;
import mod.adrenix.nostalgic.util.common.data.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin
{
    /* Shadows */

    @Shadow protected abstract boolean isSectionCompiledAndVisible(BlockPos blockPos, long chunkFadeDuration);

    /* Injections */

    /**
     * Relighting queues are slowly emptied while sections are compiled for the frame. The 2.x mixin did this at the
     * head of {@code renderLevel}; 26.3 has no per-frame {@code renderLevel} on the level renderer, so the same work
     * happens at the head of {@code compileSections}.
     */
    @Inject(
        method = "compileSections",
        at = @At("HEAD")
    )
    private void nt_world_lighting$onRenderLevel(CallbackInfo callback)
    {
        if (!ModTweak.ENABLED.get())
            return;

        ClientLevel level = Minecraft.getInstance().level;

        if (level == null)
            return;

        if (!LightingHelper.PACKED_RELIGHT_QUEUE.isEmpty())
        {
            Pair<Long, Byte> packedRelight = LightingHelper.PACKED_RELIGHT_QUEUE.pop();
            ChunkPos chunkPos = ChunkPos.unpack(packedRelight.left());
            LevelChunk chunk = level.getChunkSource().getChunk(chunkPos.x(), chunkPos.z(), false);

            if (chunk != null)
                LightingHelper.relightChunk(chunk, packedRelight.right());
            else if (this.isSectionCompiledAndVisible(chunkPos.getWorldPosition(), 0L))
                LightingHelper.PACKED_RELIGHT_QUEUE.add(packedRelight);
        }

        for (int i = 0; i < 4096; i++)
        {
            if (LightingHelper.PACKED_CHUNK_BLOCK_QUEUE.isEmpty())
                break;

            Pair<Long, Long> packedQueue = LightingHelper.PACKED_CHUNK_BLOCK_QUEUE.pop();
            ChunkPos chunkPos = ChunkPos.unpack(packedQueue.left());
            LevelChunk chunk = level.getChunkSource().getChunk(chunkPos.x(), chunkPos.z(), false);

            if (chunk != null)
            {
                BlockPos blockPos = BlockPos.of(packedQueue.right());
                int x = blockPos.getX() & 15;
                int y = blockPos.getY() & 15;
                int z = blockPos.getZ() & 15;

                NullableAction.attempt(chunk.getSkyLightSources(), skyLightSources -> skyLightSources.update(chunk, x, y, z));

                chunk.getLevel().getLightEngine().checkBlock(blockPos);
                level.setSectionDirtyWithNeighbors(
                    SectionPos.blockToSectionCoord(blockPos.getX()),
                    SectionPos.blockToSectionCoord(blockPos.getY()),
                    SectionPos.blockToSectionCoord(blockPos.getZ()));
            }
            else if (this.isSectionCompiledAndVisible(chunkPos.getWorldPosition(), 0L))
                LightingHelper.PACKED_CHUNK_BLOCK_QUEUE.add(packedQueue);
        }
    }

    /**
     * Enqueues chunk relighting if requested by the old lighting engine. The 2.x mixin marked every view area section
     * dirty; 26.3 marks the same sections dirty through the level extractor.
     */
    @Inject(
        method = "compileSections",
        at = @At("HEAD")
    )
    private void nt_world_lighting$onCompileSections(CallbackInfo callback)
    {
        if (!CandyTweak.ROUND_ROBIN_RELIGHT.get() || !LightingHelper.isRelightCheckEnqueued() || ModTracker.SODIUM.isInstalled())
            return;

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.levelExtractor == null)
            return;

        ViewArea viewArea = minecraft.levelRenderer.viewArea();

        if (viewArea == null)
            return;

        for (SectionRenderDispatcher.RenderSection renderSection : ((ViewAreaAccessor) viewArea).nt_world_lighting$getSections())
        {
            SectionPos sectionPos = SectionPos.of(renderSection.getSectionNode());
            minecraft.levelExtractor.setSectionDirty(sectionPos.x(), sectionPos.y(), sectionPos.z());
        }
    }

    /**
     * Changes chunk update priority to "none" so that lag spikes are prevented during world relighting.
     */
    @SuppressWarnings("unchecked")
    @ModifyExpressionValue(
        method = "compileSections",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/state/OptionsRenderState;prioritizeChunkUpdates:Lnet/minecraft/client/PrioritizeChunkUpdates;"
        )
    )
    private PrioritizeChunkUpdates nt_world_lighting$onGetCompilePriority(PrioritizeChunkUpdates chunkPriority)
    {
        if (ModTracker.SODIUM.isInstalled())
            return chunkPriority;

        return CandyTweak.ROUND_ROBIN_RELIGHT.get() && LightingHelper.isRelightCheckEnqueued() ? PrioritizeChunkUpdates.NONE : chunkPriority;
    }

    /**
     * Marks the world relighting as finished.
     */
    @Inject(
        method = "compileSections",
        at = @At("RETURN")
    )
    private void nt_world_lighting$onFinishCompileSections(CallbackInfo callback)
    {
        if (LightingHelper.isRelightCheckEnqueued() && !ModTracker.SODIUM.isInstalled())
            LightingHelper.setRelightingAsFinished();
    }
}
