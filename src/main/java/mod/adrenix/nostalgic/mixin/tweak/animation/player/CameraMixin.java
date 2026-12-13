package mod.adrenix.nostalgic.mixin.tweak.animation.player;

import mod.adrenix.nostalgic.helper.animation.AnimationConstant;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin
{
    /* Shadows */

    @Shadow private Entity entity;
    @Shadow private float eyeHeight;

    /* Injections */

    /**
     * Disables smooth sneaking. 26.3 smooths the camera eye height with a fixed 0.5 factor, so the old asymmetric
     * smoothing is reapplied after the camera tick.
     */
    @Inject(
        method = "tick",
        at = @At("RETURN")
    )
    private void nt_player_animation$onPostTick(CallbackInfo callback)
    {
        if (!AnimationTweak.OLD_SNEAKING.get() || this.entity == null)
            return;

        float entityEyeHeight = this.entity.getEyeHeight();

        if (this.eyeHeight < entityEyeHeight)
            this.eyeHeight += (entityEyeHeight - this.eyeHeight) * 0.7F;
        else
            this.eyeHeight = entityEyeHeight;

        if (this.entity instanceof Player player && entityEyeHeight == 1.62F)
        {
            if (!player.getAbilities().flying && player.isCrouching())
                this.eyeHeight = AnimationConstant.SNEAK_EYE_HEIGHT;
        }
    }
}
