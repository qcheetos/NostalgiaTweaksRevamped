package mod.adrenix.nostalgic.helper.candy.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import mod.adrenix.nostalgic.tweak.enums.ColorType;
import mod.adrenix.nostalgic.util.client.animate.Animate;
import mod.adrenix.nostalgic.util.client.animate.Animation;
import mod.adrenix.nostalgic.util.common.color.Color;
import mod.adrenix.nostalgic.util.common.color.HexUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.concurrent.TimeUnit;

/**
 * This utility class is used only by the client.
 */
public abstract class HitboxHelper
{
    /* Fields */

    /**
     * Global animation instance for pulsating a hitbox overlay color.
     */
    public static final Animation PULSATE_ANIMATION = Animate.linear(1L, TimeUnit.SECONDS);

    /* Methods */

    /**
     * Get the correct hitbox voxel shape for the given block.
     *
     * @param original The original {@link VoxelShape} the block uses.
     * @param block    The {@link Block} to check if it uses an old outline.
     * @return A new {@link VoxelShape} instance or the given original.
     */
    public static VoxelShape getShape(VoxelShape original, Block block)
    {
        boolean isFullChest = ChestHelper.isOld(block);
        boolean isFullOutline = CandyTweak.FULL_BLOCK_OUTLINES.get().containsBlock(block);
        boolean isFullCollision = CandyTweak.FULL_BLOCK_COLLISIONS.get().containsBlock(block);

        if (isFullChest || isFullOutline || isFullCollision)
            return Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);

        return original;
    }

    /**
     * Build the vertices for a hitbox overlay. The 2.x implementation offset every vertex by the camera-relative block
     * position and drew through an immediate-mode buffer builder; 26.3 removed that path, so the vertices are emitted
     * into the given consumer and the caller supplies a pose that already carries the camera-relative translation.
     *
     * @param pose   The {@link PoseStack.Pose} the vertices are rendered with.
     * @param buffer The {@link VertexConsumer} to write the overlay vertices into.
     * @param shape  The {@link VoxelShape} of the hitbox.
     */
    public static void renderOverlay(PoseStack.Pose pose, VertexConsumer buffer, VoxelShape shape)
    {
        float pulseMin = CandyTweak.MINIMUM_PULSATION_TRANSPARENCY.get();
        float pulseMax = CandyTweak.MAXIMUM_PULSATION_TRANSPARENCY.get();
        float minAlpha = Math.min(pulseMin, pulseMax);
        float maxAlpha = Math.max(pulseMin, pulseMax);

        PULSATE_ANIMATION.animateWith(CandyTweak.PULSATE_OVERLAY_ANIMATION.get().getAnimation());
        PULSATE_ANIMATION.setDuration((long) (CandyTweak.BLOCK_OVERLAY_SPEED.get() * 1000.0F), TimeUnit.MILLISECONDS);
        PULSATE_ANIMATION.playOrRewind();

        int top = HexUtil.parseInt(CandyTweak.BLOCK_OVERLAY_COLOR.get());
        int bottom = top;

        if (CandyTweak.BLOCK_OVERLAY_COLOR_TYPE.get() == ColorType.GRADIENT)
        {
            top = HexUtil.parseInt(CandyTweak.BLOCK_OVERLAY_GRADIENT_TOP.get());
            bottom = HexUtil.parseInt(CandyTweak.BLOCK_OVERLAY_GRADIENT_BOTTOM.get());
        }

        if (CandyTweak.PULSATE_BLOCK_OVERLAY.get())
        {
            double alpha = Mth.lerp(PULSATE_ANIMATION.getValue(), minAlpha, maxAlpha);

            top = new Color(top).fromAlpha(alpha).get();
            bottom = new Color(bottom).fromAlpha(alpha).get();
        }

        final int argbTop = top;
        final int argbBottom = bottom;

        shape.forAllBoxes((x0, y0, z0, x1, y1, z1) -> {
            float rx0 = (float) x0;
            float ry0 = (float) y0;
            float rz0 = (float) z0;

            float rx1 = (float) x1;
            float ry1 = (float) y1;
            float rz1 = (float) z1;

            float dx = (float) (x1 - x0);
            float dy = (float) (y1 - y0);
            float dz = (float) (z1 - z0);

            // South
            buffer.addVertex(pose, rx0, ry1, rz0).setColor(argbTop);
            buffer.addVertex(pose, rx1, ry1, rz1 - dz).setColor(argbTop);
            buffer.addVertex(pose, rx1, ry0, rz1 - dz).setColor(argbBottom);
            buffer.addVertex(pose, rx0, ry0, rz0).setColor(argbBottom);

            // North
            buffer.addVertex(pose, rx0, ry1, rz0 + dz).setColor(argbTop);
            buffer.addVertex(pose, rx1, ry1, rz1).setColor(argbTop);
            buffer.addVertex(pose, rx1, ry0, rz1).setColor(argbBottom);
            buffer.addVertex(pose, rx0, ry0, rz0 + dz).setColor(argbBottom);

            // East
            buffer.addVertex(pose, rx0, ry1, rz0).setColor(argbTop);
            buffer.addVertex(pose, rx1 - dx, ry1, rz1).setColor(argbTop);
            buffer.addVertex(pose, rx1 - dx, ry0, rz1).setColor(argbBottom);
            buffer.addVertex(pose, rx0, ry0, rz0).setColor(argbBottom);

            // West
            buffer.addVertex(pose, rx0 + dx, ry1, rz0).setColor(argbTop);
            buffer.addVertex(pose, rx1, ry1, rz1).setColor(argbTop);
            buffer.addVertex(pose, rx1, ry0, rz1).setColor(argbBottom);
            buffer.addVertex(pose, rx0 + dx, ry0, rz0).setColor(argbBottom);

            // Top
            buffer.addVertex(pose, rx0, ry1, rz0).setColor(argbTop);
            buffer.addVertex(pose, rx1, ry1, rz1 - dz).setColor(argbTop);
            buffer.addVertex(pose, rx1, ry0 + dy, rz1).setColor(argbTop);
            buffer.addVertex(pose, rx0, ry0 + dy, rz0 + dz).setColor(argbTop);

            // Bottom
            buffer.addVertex(pose, rx0, ry1 - dy, rz0 + dz).setColor(argbBottom);
            buffer.addVertex(pose, rx1, ry1 - dy, rz1).setColor(argbBottom);
            buffer.addVertex(pose, rx1, ry0, rz1 - dz).setColor(argbBottom);
            buffer.addVertex(pose, rx0, ry0, rz0).setColor(argbBottom);
        });
    }
}
