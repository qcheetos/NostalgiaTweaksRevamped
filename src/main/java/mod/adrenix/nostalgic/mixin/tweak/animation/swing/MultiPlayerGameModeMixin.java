package mod.adrenix.nostalgic.mixin.tweak.animation.swing;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin
{
    /**
     * Prevents the swinging animation when dropping an item with the drop key. 26.3 handles the drop key here instead of
     * inside the local player swing path.
     */
    @WrapWithCondition(
        method = "dropItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z"
        )
    )
    private boolean nt_animation_swing$shouldSwingOnDropItem(LocalPlayer player, InteractionHand hand, SwingAnimation animation, boolean sendToSwingingEntity)
    {
        return !AnimationTweak.OLD_SWING_DROPPING.get();
    }
}
