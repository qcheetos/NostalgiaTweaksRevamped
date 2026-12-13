package mod.adrenix.nostalgic.mixin.tweak.animation.player;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin
{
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
}
