package mod.adrenix.nostalgic.helper.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;

/**
 * This utility class is used only by the client.
 */
public abstract class GhastChargeHelper
{
    /**
     * Apply a Ghast squishing animation. 26.3 bakes the 4.5 model scale into the ghast layer, so only the squish ratio
     * is applied here; 2.x applied the absolute scale because the renderer owned the 4.5 multiplier.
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
        float base = 4.5F;

        poseStack.scale(horizontal / base, vertical / base, horizontal / base);
    }
}
