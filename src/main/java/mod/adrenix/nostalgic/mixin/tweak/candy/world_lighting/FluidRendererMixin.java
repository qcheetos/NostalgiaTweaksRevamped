package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mod.adrenix.nostalgic.helper.candy.light.LightingHelper;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import mod.adrenix.nostalgic.util.common.world.BlockUtil;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FluidRenderer.class)
public abstract class FluidRendererMixin
{
    /**
     * Simulates old water rendering with old water lighting by making block as bright as its surroundings. The 2.x
     * mixin hooked {@code LiquidBlockRenderer#getLightColor}; 26.3 moved liquid light resolution to the fluid renderer.
     */
    @ModifyReturnValue(
        method = "getLightCoords",
        at = @At("RETURN")
    )
    private int nt_world_lighting$modifyLightColor(int color, BlockAndTintGetter level, BlockPos blockPos)
    {
        if (CandyTweak.OLD_WATER_LIGHTING.get() && BlockUtil.isWaterLike(level.getBlockState(blockPos)))
            return LightingHelper.getWaterLight(level, blockPos);

        return color;
    }
}
