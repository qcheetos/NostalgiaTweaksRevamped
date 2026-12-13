package mod.adrenix.nostalgic.mixin.tweak.animation.boat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractBoat.class)
public abstract class AbstractBoatMixin
{
    /**
     * Disables the sounds emitted by boat paddling. 26.3 moved the paddle sound from {@code Boat} to {@code AbstractBoat}
     * so rafts and chest boats are covered by the same hook.
     */
    @ModifyReturnValue(
        method = "getPaddleSound",
        at = @At("RETURN")
    )
    private SoundEvent nt_animation_boat$modifyPaddleSound(SoundEvent paddleSound)
    {
        return AnimationTweak.HIDE_BOAT_ROWING.get() ? null : paddleSound;
    }
}
