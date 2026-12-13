package mod.adrenix.nostalgic.mixin.tweak.animation.ghast_charge;

import com.mojang.blaze3d.vertex.PoseStack;
import mod.adrenix.nostalgic.helper.animation.GhastChargeHelper;
import mod.adrenix.nostalgic.mixin.duck.GhastSquish;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin
{
    /**
     * Applies the old "squishy" ghast charging animation. 26.3 removed the ghast renderer scale override, so the
     * squish is applied at the same scale step that every living entity renderer uses.
     */
    @Inject(
        method = "scale",
        at = @At("TAIL")
    )
    private void nt_ghast_charge$applySquish(LivingEntityRenderState state, PoseStack poseStack, CallbackInfo callback)
    {
        if (!AnimationTweak.OLD_GHAST_CHARGING.get() || !(state instanceof GhastRenderState ghastState) || !ghastState.isCharging)
            return;

        GhastChargeHelper.applySquish(((GhastSquish) ghastState).nt$getChargeTicks(), poseStack);
    }
}
