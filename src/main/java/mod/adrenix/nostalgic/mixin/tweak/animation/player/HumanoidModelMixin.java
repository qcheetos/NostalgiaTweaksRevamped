package mod.adrenix.nostalgic.mixin.tweak.animation.player;

import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin
{
    /* Shadows */

    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    /* Injections */

    /**
     * Applies the classic walking animation to player entities. The 2.x port applies the arms right after the walking
     * arm swing, before the arm poses, the attack swing, and the crouching offsets. The fourth model part x rotation in
     * the setup is the left walking arm, which keeps the same animation order in 26.3.
     */
    @Inject(
        method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
        at = @At(
            ordinal = 3,
            shift = At.Shift.AFTER,
            value = "FIELD",
            target = "Lnet/minecraft/client/model/geom/ModelPart;xRot:F"
        )
    )
    private void nt_player_animation$setupClassicWalkingAnimation(HumanoidRenderState state, CallbackInfo callback)
    {
        if (!AnimationTweak.OLD_CLASSIC_WALK_ARMS.get() || !(state instanceof AvatarRenderState))
            return;

        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;

        this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + 3.1415927F) * 2.0F * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount;
        this.rightArm.zRot = (Mth.cos(limbSwing * 0.2312F) + 1.0F) * 1.0F * limbSwingAmount;
        this.leftArm.zRot = (Mth.cos(limbSwing * 0.2812F) - 1.0F) * 1.0F * limbSwingAmount;
    }
}
