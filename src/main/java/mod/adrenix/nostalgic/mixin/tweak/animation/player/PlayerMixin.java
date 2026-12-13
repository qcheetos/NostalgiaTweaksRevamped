package mod.adrenix.nostalgic.mixin.tweak.animation.player;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * This mixin is applied to both the client and server.
 */
@Mixin(Player.class)
public abstract class PlayerMixin
{
    /**
     * Lets the crouching state be active while the player is flying on the server. 26.3 moved the flying guard from
     * {@code updatePlayerPose} into the desired pose lookup.
     */
    @ModifyExpressionValue(
        method = "getDesiredPose",
        at = @At(
            ordinal = 0,
            value = "FIELD",
            target = "Lnet/minecraft/world/entity/player/Abilities;flying:Z"
        )
    )
    private boolean nt_player_animation$modifyServerFlyingPose(boolean isFlying)
    {
        return AnimationTweak.OLD_CREATIVE_CROUCH.get() && isFlying ? false : isFlying;
    }
}
