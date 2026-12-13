package mod.adrenix.nostalgic.mixin.tweak.animation.player;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mod.adrenix.nostalgic.mixin.duck.CameraPitching;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin
{
    /* Shadows */

    @Shadow @Final private Minecraft minecraft;

    /* Unique */

    @Unique private boolean nt$randomHurtDirection = false;
    @Unique private float nt$randomHurtDir = 0.0F;

    /* Injections */

    /**
     * Brings back old vertical bobbing. 26.3 builds the view bob from render state values, so the old vertical motion
     * pitch is applied after the vanilla bob rotations.
     */
    @Inject(
        method = "bobView",
        at = @At("RETURN")
    )
    private void nt_player_animation$onBobView(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo callback)
    {
        if (AnimationTweak.OLD_VERTICAL_BOBBING.get() && this.minecraft.getCameraEntity() instanceof Player player)
        {
            CameraPitching cameraPitching = (CameraPitching) player;
            float pitch = Mth.lerp(cameraState.cameraEntityPartialTicks, cameraPitching.nt$getPrevCameraPitch(), cameraPitching.nt$getCameraPitch());

            poseStack.rotateDegrees(Axis.XP, pitch);
        }
    }

    /**
     * Randomizes the player hurt direction if the damage source has no direction. 26.3 reads the hurt direction from
     * the camera entity render state, so the random direction is substituted at the field read and the entity field is
     * left untouched.
     */
    @ModifyExpressionValue(
        method = "bobHurt",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/state/level/CameraEntityRenderState;hurtDir:F"
        )
    )
    private float nt_player_animation$modifyHurtDir(float hurtDir, @Local(argsOnly = true) CameraRenderState cameraState)
    {
        if (!AnimationTweak.OLD_RANDOM_DAMAGE.get() || !cameraState.entityRenderState.isPlayer)
            return hurtDir;

        if (cameraState.entityRenderState.hurtTime <= 0.0F)
        {
            this.nt$randomHurtDirection = false;

            return hurtDir;
        }

        if (hurtDir != 0.0F)
            return hurtDir;

        if (!this.nt$randomHurtDirection)
        {
            this.nt$randomHurtDirection = true;
            this.nt$randomHurtDir = (float) ((int) (Math.random() * 2.0D) * 180);
        }

        return this.nt$randomHurtDir;
    }
}
