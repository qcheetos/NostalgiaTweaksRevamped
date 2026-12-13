package mod.adrenix.nostalgic.mixin.tweak.animation.arm_sway;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import mod.adrenix.nostalgic.tweak.config.ModTweak;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin
{
    /**
     * Prevents the rotation of the hand in first-person.
     */
    @WrapWithCondition(
        method = "submitHandsWithItems",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotateDegrees(Lcom/mojang/math/Axis;F)V"
        )
    )
    private boolean nt_arm_sway$shouldRotateArm(PoseStack poseStack, Axis axis, float degrees)
    {
        return !AnimationTweak.PREVENT_ARM_SWAY.get();
    }

    /**
     * Modifies the intensity of the arm rotation amount.
     */
    @ModifyArg(
        method = "submitHandsWithItems",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotateDegrees(Lcom/mojang/math/Axis;F)V"
        ),
        index = 1
    )
    private float nt_arm_sway$modifyRotationIntensity(float degrees)
    {
        if (!ModTweak.ENABLED.get())
            return degrees;

        float mirror = AnimationTweak.ARM_SWAY_MIRROR.get() ? -1.0F : 1.0F;
        float intensity = AnimationTweak.ARM_SWAY_INTENSITY.get() * mirror / 100.0F;

        return degrees * intensity;
    }
}
