package mod.adrenix.nostalgic.mixin.tweak.candy.block_hitbox;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import mod.adrenix.nostalgic.util.common.color.HexUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin
{
    /* Injections */

    /**
     * Applies the custom hitbox outline color and line thickness. The 2.x mixins replaced the color arguments inside
     * the {@code renderHitOutline} wrapper and the line width in {@code RenderStateShard.LineStateShard}; 26.3 resolves
     * both when the outline is submitted, so both values are applied here instead. Like the 2.x early return, the
     * override switch and any non-black outline color keep the vanilla values.
     */
    @WrapOperation(
        method = "submitBlockOutline",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;submitHitOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;IFZ)V"
        )
    )
    private void nt_block_hitbox$wrapSubmitOutline(LevelRenderer renderer, PoseStack poseStack, SubmitNodeCollector collector, RenderType renderType, BlockOutlineRenderState state, int color, float width, boolean afterTerrain, Operation<Void> original)
    {
        if (CandyTweak.DISABLE_HITBOX_OVERRIDE.get() || state.highContrast() || (color & 0xFFFFFF) != 0)
        {
            original.call(renderer, poseStack, collector, renderType, state, color, width, afterTerrain);
            return;
        }

        int customColor = HexUtil.parseInt(CandyTweak.BLOCK_OUTLINE_COLOR.get());
        float customWidth = Minecraft.getInstance().getWindow().getWidth() / 1920.0F * CandyTweak.BLOCK_OUTLINE_THICKNESS.get();
        original.call(renderer, poseStack, collector, renderType, state, customColor, customWidth, afterTerrain);
    }
}
