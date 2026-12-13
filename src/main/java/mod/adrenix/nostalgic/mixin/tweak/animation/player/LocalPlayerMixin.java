package mod.adrenix.nostalgic.mixin.tweak.animation.player;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin
{
    /**
     * Lets the crouching state be active while the player is flying on the client. 26.3 keeps the same flying guard in
     * the local crouching state.
     */
    @ModifyExpressionValue(
        method = "aiStep",
        at = @At(
            ordinal = 0,
            value = "FIELD",
            target = "Lnet/minecraft/world/entity/player/Abilities;flying:Z"
        )
    )
    private boolean nt_player_animation$modifyClientFlyingPose(boolean isFlying)
    {
        return AnimationTweak.OLD_CREATIVE_CROUCH.get() && isFlying ? false : isFlying;
    }
}
