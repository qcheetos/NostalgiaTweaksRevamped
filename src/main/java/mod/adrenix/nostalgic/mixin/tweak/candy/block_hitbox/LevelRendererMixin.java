package mod.adrenix.nostalgic.mixin.tweak.candy.block_hitbox;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import mod.adrenix.nostalgic.helper.candy.block.HitboxHelper;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import mod.adrenix.nostalgic.tweak.enums.RenderOrder;
import mod.adrenix.nostalgic.util.common.color.HexUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin
{
    /* Injections */

    /**
     * Submits the old block overlay for the block the player is looking at. 2.x queued the overlay inside
     * {@code renderHitOutline} and rendered it either before or after translucency, clouds, particles, and weather
     * through the {@code renderLevel} injections; 26.3 collects every submission before the frame is drawn, so the
     * overlay is submitted into the matching render phase instead: {@code shapeOutlines} runs after solid terrain but
     * before translucent blocks, and {@code afterTerrain} runs after particles and weather. With improved transparency
     * both of those phases alias the OIT translucent phase, which mirrors the 2.x fabulous behavior where the order had
     * no effect. The 2.x {@code nt_hitbox_overlay} render type is replaced by {@code RenderTypes.debugFilledBox()}: the
     * same position-color quads, translucent blending, no culling and the view-offset layering that keeps the overlay
     * above the target block, but without the item-entity render target and without writing depth (the 2.x non-fabulous
     * path did not write depth either; the fabulous path did).
     */
    @Inject(method = "submitBlockOutline", at = @At("HEAD"))
    private void nt_block_hitbox$submitOverlay(PoseStack poseStack, SubmitNodeCollector collector, LevelRenderState levelRenderState, CallbackInfo callbackInfo)
    {
        BlockOutlineRenderState state = levelRenderState.blockOutlineRenderState;

        if (state == null || !CandyTweak.OLD_BLOCK_OVERLAY.get())
            return;

        if (CandyTweak.DISABLE_HITBOX_OVERRIDE.get() || state.highContrast())
            return;

        BlockPos pos = state.pos();
        Vec3 camera = levelRenderState.cameraRenderState.pos;
        VoxelShape shape = state.shape();

        SubmitNodeCollection collection = ((SubmitNodeStorage) collector).order(0);
        SimpleFeatureRenderPhase phase = CandyTweak.BLOCK_OVERLAY_RENDER_ORDER.get() == RenderOrder.FIRST
            ? collection.shapeOutlines
            : collection.afterTerrain;

        poseStack.pushPose();
        poseStack.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
        phase.submit(new CustomFeatureRenderer.Submit(poseStack.last().copy(), RenderTypes.debugFilledBox(), (pose, buffer) -> HitboxHelper.renderOverlay(pose, buffer, shape)));
        poseStack.popPose();
    }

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
        if (CandyTweak.DISABLE_HITBOX_OVERRIDE.get())
        {
            original.call(renderer, poseStack, collector, renderType, state, color, width, afterTerrain);
            return;
        }

        int customColor = state.highContrast() || (color & 0xFFFFFF) != 0 ? color : HexUtil.parseInt(CandyTweak.BLOCK_OUTLINE_COLOR.get());
        float customWidth = Minecraft.getInstance().getWindow().getWidth() / 1920.0F * CandyTweak.BLOCK_OUTLINE_THICKNESS.get();

        original.call(renderer, poseStack, collector, renderType, state, customColor, customWidth, afterTerrain);
    }
}
