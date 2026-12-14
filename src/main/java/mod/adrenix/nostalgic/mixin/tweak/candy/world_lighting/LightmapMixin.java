package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Lightmap.class)
public abstract class LightmapMixin
{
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
