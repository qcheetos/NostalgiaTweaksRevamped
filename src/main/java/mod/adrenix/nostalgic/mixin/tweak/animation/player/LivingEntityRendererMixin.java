package mod.adrenix.nostalgic.mixin.tweak.animation.player;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import mod.adrenix.nostalgic.helper.animation.ClassicWalkHelper;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin
{
    /**
     * Prevents the death fall-over animation for player entities. 26.3 stores the death time on the render state, so the
     * value is zeroed where the setup rotations read it.
     */
    @ModifyExpressionValue(
        method = "setupRotations",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;deathTime:F"
        )
    )
    private float nt_player_animation$modifyDeathTimeForTopple(float deathTime, @Local(argsOnly = true) LivingEntityRenderState state)
    {
        return AnimationTweak.PREVENT_DEATH_TOPPLE.get() && state instanceof AvatarRenderState ? 0.0F : deathTime;
    }

    /**
     * Applies the old classic walk bobbing animation. 26.3 renders from a render state, so the walk animation values
     * come from the state instead of the entity accessors.
     */
    @Inject(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(
            ordinal = 1,
            shift = At.Shift.AFTER,
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"
        )
    )
    private void nt_player_animation$applyClassicWalkBobbing(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo callback)
    {
        if (AnimationTweak.OLD_CLASSIC_WALK_BOBBING.get() && state instanceof AvatarRenderState)
            ClassicWalkHelper.applyBobbing(state.walkAnimationPos, state.walkAnimationSpeed, poseStack);
    }
}
