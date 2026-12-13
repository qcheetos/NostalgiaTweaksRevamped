package mod.adrenix.nostalgic.mixin.tweak.animation.mob_arms;

import mod.adrenix.nostalgic.helper.animation.MobArmHelper;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.UndeadRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnimationUtils.class)
public abstract class AnimationUtilsMixin
{
    /**
     * Replaces the zombie arm pose with the old static arms and applies the arm bob that 2.x ran at the end of
     * {@code animateZombieArms}. 26.3 moved the arm bob into {@link net.minecraft.client.model.HumanoidModel}, so the
     * static pose is applied after the attack animation and the bob is applied here to keep the 2.x double bob.
     */
    @Inject(
        method = "animateZombieArms",
        at = @At("TAIL")
    )
    private static void nt_mob_arms$onAnimateZombieArms(ModelPart leftArm, ModelPart rightArm, boolean isAggressive, UndeadRenderState state, CallbackInfo callback)
    {
        if (!AnimationTweak.OLD_ZOMBIE_ARMS.get())
            return;

        MobArmHelper.applyStaticArms(rightArm, leftArm);
        AnimationUtils.bobArms(rightArm, leftArm, state.ageInTicks);
    }
}
