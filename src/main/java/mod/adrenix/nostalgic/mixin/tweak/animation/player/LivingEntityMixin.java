package mod.adrenix.nostalgic.mixin.tweak.animation.player;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mod.adrenix.nostalgic.mixin.duck.ClassicWalkTracker;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements ClassicWalkTracker
{
    /* Unique */

    @Unique private float nt$classicAnimStep;
    @Unique private float nt$classicAnimStepO;
    @Unique private float nt$classicRun;
    @Unique private float nt$classicRunO;
    @Unique private float nt$classicHeadDiff;
    @Unique private float nt$classicStep;

    /* Classic Walk Tracker */

    @Override
    public float nt$getClassicAnimStep()
    {
        return this.nt$classicAnimStep;
    }

    @Override
    public float nt$getClassicAnimStepO()
    {
        return this.nt$classicAnimStepO;
    }

    @Override
    public float nt$getClassicRun()
    {
        return this.nt$classicRun;
    }

    @Override
    public float nt$getClassicRunO()
    {
        return this.nt$classicRunO;
    }

    /* Injections */

    /**
     * Brings back the old backwards walking animation. The body yaw keeps facing the walk direction instead of turning
     * one hundred and eighty degrees around. The first 180.0F constant in the tick is the backwards body rotation.
     */
    @ModifyExpressionValue(
        method = "tick",
        at = @At(
            value = "CONSTANT",
            args = "floatValue=180.0F",
            ordinal = 0
        )
    )
    private float nt_player_animation$modifyBackwardsRotation(float rotation)
    {
        return (AnimationTweak.OLD_BACKWARD_WALKING.get() || AnimationTweak.OLD_MOB_HEAD_BODY_TURN.get()) ? 0.0F : rotation;
    }

    /**
     * Rebuilds the legacy walk values that the 2.x classic walk bobbing reads. The 2.x values were the distance based
     * step and the binary moving flag, not the modern walk animation state.
     */
    @Inject(
        method = "tick",
        at = @At(
            shift = At.Shift.AFTER,
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;aiStep()V"
        )
    )
    private void nt_player_animation$updateClassicWalk(CallbackInfo callback)
    {
        LivingEntity self = (LivingEntity) (Object) this;
        double xd = self.getX() - self.xo;
        double zd = self.getZ() - self.zo;
        float distanceSqr = (float) (xd * xd + zd * zd);
        float moving = 0.0F;
        float step = 0.0F;

        if (distanceSqr > 0.0025000002F)
        {
            moving = 1.0F;
            step = (float) Math.sqrt(distanceSqr) * 3.0F;
        }

        this.nt$classicRunO = this.nt$classicRun;
        this.nt$classicStep = step;

        if (!self.onGround())
            moving = 0.0F;

        this.nt$classicRun += (moving - this.nt$classicRun) * 0.3F;
    }

    /**
     * Finishes the legacy step update after the body rotation has been resolved. The step direction flips when the head
     * is turned past the body, matching the 2.x tick order.
     */
    @Inject(
        method = "tick",
        at = @At(
            shift = At.Shift.AFTER,
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;tickHeadTurn(F)V"
        )
    )
    private void nt_player_animation$applyClassicWalkStep(CallbackInfo callback)
    {
        float step = this.nt$classicStep;

        if (this.nt$classicHeadDiff < -90.0F || this.nt$classicHeadDiff >= 90.0F)
            step = -step;

        this.nt$classicAnimStepO = this.nt$classicAnimStep;
        this.nt$classicAnimStep += step;
    }

    /**
     * Captures the head to body difference used by the legacy step direction flip before the body rotation is clamped.
     */
    @ModifyExpressionValue(
        method = "tickHeadTurn",
        at = @At(
            ordinal = 1,
            value = "INVOKE",
            target = "Lnet/minecraft/util/Mth;wrapDegrees(F)F"
        )
    )
    private float nt_player_animation$captureHeadDiff(float headDiff)
    {
        this.nt$classicHeadDiff = headDiff;

        return headDiff;
    }

    /**
     * Stops the classic walk bobbing while riding, matching the 2.x run reset in the living entity ride tick.
     */
    @Inject(
        method = "rideTick",
        at = @At("TAIL")
    )
    private void nt_player_animation$resetClassicWalkOnRide(CallbackInfo callback)
    {
        this.nt$classicRunO = this.nt$classicRun;
        this.nt$classicRun = 0.0F;
    }
}
