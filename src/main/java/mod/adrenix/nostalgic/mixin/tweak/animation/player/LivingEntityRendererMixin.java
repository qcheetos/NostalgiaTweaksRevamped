package mod.adrenix.nostalgic.mixin.tweak.animation.player;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import mod.adrenix.nostalgic.helper.animation.ClassicWalkHelper;
import mod.adrenix.nostalgic.mixin.duck.ClassicWalkState;
import mod.adrenix.nostalgic.mixin.duck.ClassicWalkTracker;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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
     * Applies the old classic walk bobbing animation. The 2.x port uses the legacy step and run values, which are
     * rebuilt on the entity and carried through the render state.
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
        if (!AnimationTweak.OLD_CLASSIC_WALK_BOBBING.get() || !(state instanceof AvatarRenderState))
            return;

        ClassicWalkState classicWalk = (ClassicWalkState) state;

        if (classicWalk.nt$hasClassicWalk())
            ClassicWalkHelper.applyBobbing(classicWalk.nt$getClassicAnimStep(), classicWalk.nt$getClassicRun(), poseStack);
    }

    /**
     * Copies the interpolated classic walk values from the player entity onto the render state.
     */
    @Inject(
        method = "extractRenderState",
        at = @At("TAIL")
    )
    private void nt_player_animation$extractClassicWalk(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo callback)
    {
        if (!(entity instanceof Player))
            return;

        ClassicWalkTracker tracker = (ClassicWalkTracker) entity;

        ((ClassicWalkState) state).nt$setClassicWalk(
            Mth.lerp(partialTicks, tracker.nt$getClassicAnimStepO(), tracker.nt$getClassicAnimStep()),
            Mth.lerp(partialTicks, tracker.nt$getClassicRunO(), tracker.nt$getClassicRun())
        );
    }
}
