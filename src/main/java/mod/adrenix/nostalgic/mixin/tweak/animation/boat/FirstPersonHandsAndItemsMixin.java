package mod.adrenix.nostalgic.mixin.tweak.animation.boat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FirstPersonHandsAndItems.class)
public abstract class FirstPersonHandsAndItemsMixin
{
    /**
     * Prevents the player's arm from disappearing when controlling a boat. 26.3 moved the first-person item tick from
     * {@code ItemInHandRenderer} to {@code FirstPersonHandsAndItems}; {@code AbstractBoat} covers boats, chest boats and
     * rafts.
     */
    @ModifyExpressionValue(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isHandsBusy()Z"
        )
    )
    private boolean nt_animation_boat$preventBusyHandsOnBoat(boolean isHandsBusy, @Local LocalPlayer player)
    {
        if (AnimationTweak.HIDE_BOAT_ROWING.get() && player.getControlledVehicle() instanceof AbstractBoat)
            return false;

        return isHandsBusy;
    }
}
