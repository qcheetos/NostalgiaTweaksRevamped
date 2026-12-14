package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin
{
    /* Shadows */

    @Shadow private float blockLightFlicker;

    /* Injections */

    /**
     * Disables the red light flickering from light emitting sources. The 2.x mixin zeroed the same field on
     * {@code LightTexture}; 26.3 keeps it on the lightmap render state extractor.
     */
    @Inject(
        method = "tick",
        at = @At("RETURN")
    )
    private void nt_world_lighting$setRedLightFlicker(CallbackInfo callback)
    {
        if (CandyTweak.DISABLE_LIGHT_FLICKER.get())
            this.blockLightFlicker = 0.0F;
    }

    /**
     * Disables the brightness applied by the gamma video setting. The 2.x mixin rebuilt the lightmap texture with the
     * gamma multiplier set to zero; 26.3 feeds that multiplier to the lightmap shader as a single brightness value, so
     * it is zeroed there instead.
     */
    @Inject(
        method = "extract",
        at = @At("RETURN")
    )
    private void nt_world_lighting$disableLightBrightness(LightmapRenderState renderState, float partialTicks, CallbackInfo callback)
    {
        if (CandyTweak.DISABLE_LIGHT_BRIGHTNESS.get())
            renderState.brightness = 0.0F;
    }
}
