package mod.adrenix.nostalgic.mixin.tweak.animation.mob_arms;

import mod.adrenix.nostalgic.helper.animation.MobArmHelper;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkeletonModel.class)
public abstract class SkeletonModelMixin<T extends SkeletonRenderState> extends HumanoidModel<T>
{
    /* Fake Constructor */

    private SkeletonModelMixin(ModelPart root)
    {
        super(root);
    }

    /* Injections */

    /**
     * Prevents skeletons from setting up bow animations when it becomes aggressive and brings back the old static arm
     * position. 26.3 keeps the aggressive arm block inside the model, so the old pose is applied after it instead of
     * blocking the render state flag.
     */
    @Inject(
        method = "setupAnim",
        at = @At("TAIL")
    )
    private void nt_mob_arms$modifyArmSetup(SkeletonRenderState state, CallbackInfo callback)
    {
        if (!AnimationTweak.OLD_SKELETON_ARMS.get())
            return;

        MobArmHelper.applyStaticArms(this.rightArm, this.leftArm);
        AnimationUtils.bobArms(this.rightArm, this.leftArm, state.ageInTicks);
    }
}
