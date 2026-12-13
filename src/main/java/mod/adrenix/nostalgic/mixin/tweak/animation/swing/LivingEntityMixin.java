package mod.adrenix.nostalgic.mixin.tweak.animation.swing;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin
{
    /**
     * Prevents the swinging animation when dropping an item from the hand or within an inventory screen. 26.3 moved the
     * player drop implementation from {@code Player} to {@code LivingEntity}.
     */
    @WrapWithCondition(
        method = "drop(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/util/Prediction;)Lnet/minecraft/world/entity/item/ItemEntity;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z"
        )
    )
    private boolean nt_animation_swing$shouldSwingOnDropItem(LivingEntity entity, InteractionHand hand, SwingAnimation animation, boolean sendToSwingingEntity)
    {
        return !(entity instanceof Player) || !AnimationTweak.OLD_SWING_DROPPING.get();
    }
}
