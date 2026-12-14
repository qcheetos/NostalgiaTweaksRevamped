package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.textures.GpuTexture;
import mod.adrenix.nostalgic.helper.candy.light.LightTextureHelper;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Lightmap.class)
public abstract class LightmapMixin
{
    /* Shadows */

    @Shadow @Final private GpuTexture texture;

    /* Injections */

    /**
     * Replaces the generated lightmap image with the old classic or grayscale lightmap. The 2.x mixin wrote those pixels
     * into the CPU image before its upload; 26.3 renders the vanilla lightmap on the GPU, so the same image is built
     * here and written over the lightmap texture instead of letting the shader pass overwrite it.
     */
    @Inject(
        method = "render",
        at = @At("HEAD"),
        cancellable = true
    )
    private void nt_world_lighting$replaceLightmap(LightmapRenderState renderState, CallbackInfo callback)
    {
        boolean isClassic = CandyTweak.OLD_CLASSIC_ENGINE.get();
        boolean isGrayscale = CandyTweak.OLD_LIGHT_COLOR.get();

        if (!isClassic && !isGrayscale)
            return;

        if (renderState.needsUpdate)
        {
            NativeImage lightPixels = new NativeImage(Lightmap.TEXTURE_SIZE, Lightmap.TEXTURE_SIZE, false);

            if (isClassic)
                LightTextureHelper.setClassicTexture(lightPixels);
            else
                LightTextureHelper.setGrayscaleTexture(lightPixels, renderState.darknessEffectScale, LightTextureHelper.getPartialTick());

            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.writeToTexture(this.texture, lightPixels);
            lightPixels.close();
        }

        callback.cancel();
    }

    /**
     * Modifies the brightness applied to light levels. The 2.x mixin hooked the same method on {@code LightTexture};
     * 26.3 moved that brightness curve to the lightmap class.
     */
    @ModifyReturnValue(
        method = "getBrightness",
        at = @At("RETURN")
    )
    private static float nt_world_lighting$modifyGetBrightness(float brightness, DimensionType dimensionType, int lightLevel)
    {
        if (CandyTweak.OLD_LIGHT_COLOR.get())
            return Mth.lerp(dimensionType.ambientLight(), (float) Math.pow(0.8D, 15.0D - lightLevel), 1.0F);

        return brightness;
    }
}
