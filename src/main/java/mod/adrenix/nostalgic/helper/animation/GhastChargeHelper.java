package mod.adrenix.nostalgic.helper.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;

/**
 * This utility class is used only by the client.
 */
public abstract class GhastChargeHelper
{
    /**
     * Apply a Ghast squishing animation.
     *
     * @param chargeTicks The ghast attack counter plus the partial tick progress.
     * @param poseStack   The {@link PoseStack} instance.
     */
    public static void applySquish(float chargeTicks, PoseStack poseStack)
    {
        float squish = (chargeTicks + 10.0F) / 20.0F;
        squish = Mth.clamp(squish, 0.0F, 1.0F);
        squish = 1.0F / (squish * squish * squish * squish * squish * 2.0F + 1.0F);

        float vertical = (8.0F + squish) / 2.0F;
        float horizontal = (8.0F + 1.0F / squish) / 2.0F;

        poseStack.scale(horizontal, vertical, horizontal);
    }
}
