package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mod.adrenix.nostalgic.helper.candy.light.LightingHelper;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import mod.adrenix.nostalgic.util.common.data.Pair;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientChunkCache.class)
public abstract class ClientChunkCacheMixin
{
    /**
     * Adds a new client level chunk to the world relighting queue. The 2.x mixin wrapped the {@code LevelChunk}
     * constructor call; 26.3 returns the created chunk from {@code replaceWithPacketData}, so the queue entry is added
     * to the returned chunk instead.
     */
    @ModifyReturnValue(
        method = "replaceWithPacketData",
        at = @At("RETURN")
    )
    private @Nullable LevelChunk nt_world_lighting$onCreateLevelChunk(@Nullable LevelChunk chunk)
    {
        if (chunk != null && (CandyTweak.OLD_WATER_LIGHTING.get() || CandyTweak.CHEST_LIGHT_BLOCK.get()))
            LightingHelper.PACKED_RELIGHT_QUEUE.add(new Pair<>(chunk.getPos().pack(), (byte) 0));

        return chunk;
    }
}
