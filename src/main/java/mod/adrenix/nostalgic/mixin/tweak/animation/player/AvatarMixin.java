package mod.adrenix.nostalgic.mixin.tweak.animation.player;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mod.adrenix.nostalgic.NostalgicTweaks;
import mod.adrenix.nostalgic.helper.animation.AnimationConstant;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * This mixin is applied to both the client and server. 26.3 moved the player pose dimensions from {@code Player} into
 * {@code Avatar}, so the eye height override lives here.
 */
@Mixin(Avatar.class)
public abstract class AvatarMixin
{
    /**
     * Changes the camera position when the player is crouching on the client.
     */
    @ModifyReturnValue(
        method = "getDefaultDimensions",
        at = @At("RETURN")
    )
    private EntityDimensions nt_player_animation$modifyStandingEyeHeight(EntityDimensions dimensions, Pose pose)
    {
        if (!((Object) this instanceof Player player) || NostalgicTweaks.isServer() || Pose.CROUCHING != pose)
            return dimensions;

        if (AnimationTweak.OLD_CREATIVE_CROUCH.get() && player.getAbilities().flying)
            return dimensions.withEyeHeight(1.62F);

        if (AnimationTweak.OLD_SNEAKING.get())
            return dimensions.withEyeHeight(AnimationConstant.SNEAK_EYE_HEIGHT);

        return dimensions;
    }
}
