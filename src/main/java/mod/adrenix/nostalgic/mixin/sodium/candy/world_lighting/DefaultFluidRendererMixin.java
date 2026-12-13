package mod.adrenix.nostalgic.mixin.sodium.candy.world_lighting;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.DefaultFluidRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DefaultFluidRenderer.class)
public abstract class DefaultFluidRendererMixin
{
    /* Injections */

    /**
     * Helps simulate old water lighting by disabling Sodium's ambient occlusion on water. Sodium 0.9.4 reads ambient
     * occlusion from the chunk slice instead of {@code Minecraft}, so the call site is the slice getter; it selects
     * between the smooth and flat fluid light pipelines further down in {@code render}.
     */
    @ModifyExpressionValue(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/caffeinemc/mods/sodium/client/world/LevelSlice;useAmbientOcclusion()Z"
        )
    )
    private boolean nt_sodium_world_lighting$modifyWaterAmbientOcclusion(boolean useAmbientOcclusion)
    {
        return CandyTweak.SODIUM_WATER_AO.get() && useAmbientOcclusion;
    }
}
