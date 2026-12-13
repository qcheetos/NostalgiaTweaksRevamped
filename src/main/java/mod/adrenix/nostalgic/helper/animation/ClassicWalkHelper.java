package mod.adrenix.nostalgic.helper.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;

/**
 * This utility class is used only by the client.
 */
public abstract class ClassicWalkHelper
{
    /**
     * Applies the classic walk bobbing animation.
     *
     * @param animStep  The interpolated walk animation position.
     * @param run       The interpolated walk animation speed.
     * @param poseStack The {@link PoseStack} instance.
     */
    public static void applyBobbing(float animStep, float run, PoseStack poseStack)
    {
        float bob = -Math.abs(Mth.cos(animStep * 0.6662F)) * 5.0F * run - 23.0F;

        poseStack.translate(0.0F, bob * 0.0625F + 1.435F, 0.0F);
    }
}
