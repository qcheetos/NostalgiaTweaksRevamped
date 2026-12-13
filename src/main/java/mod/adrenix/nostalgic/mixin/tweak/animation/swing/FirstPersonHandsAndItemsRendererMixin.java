package mod.adrenix.nostalgic.mixin.tweak.animation.swing;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import mod.adrenix.nostalgic.helper.animation.PlayerArmHelper;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin
{
    @Unique private ItemStack nt_animation_swing$itemStack = ItemStack.EMPTY;
    @Unique private float nt_animation_swing$equippedProgress = 0.0F;

    /**
     * Stores the item and equipped progress for the arm about to be submitted. 26.3 computes the attack transform inside
     * {@code swingArm}, which no longer receives the item stack or the equipped progress.
     */
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void nt_animation_swing$captureArmContext(
        PlayerRenderState playerState,
        FirstPersonHandsAndItemsRenderState state,
        float partialTicks,
        float xRot,
        InteractionHand hand,
        float attack,
        ItemStack itemStack,
        float inverseArmHeight,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int lightCoords,
        CallbackInfo callbackInfo
    )
    {
        this.nt_animation_swing$itemStack = itemStack;
        this.nt_animation_swing$equippedProgress = inverseArmHeight;
    }

    /**
     * Simulates the old arm swinging animation.
     */
    @Inject(method = "applyItemArmAttackTransform", at = @At("HEAD"))
    private void nt_animation_swing$onApplyItemArmAttackTransform(PoseStack poseStack, HumanoidArm hand, float swingProgress, CallbackInfo callback)
    {
        if (AnimationTweak.OLD_SWING.get())
            PlayerArmHelper.oldSwing(poseStack, swingProgress);
    }

    /**
     * Simulates the old classic arm swinging animation. 26.3 replaced the inline attack transform in the arm render
     * method with {@code swingArm}, so the original 2.x call site is wrapped here.
     */
    @WrapWithCondition(
        method = "swingArm",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;applyItemArmAttackTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V"
        )
    )
    private boolean nt_animation_swing$onSwingArm(FirstPersonHandsAndItemsRenderer renderer, PoseStack poseStack, HumanoidArm arm, float swingProgress)
    {
        return !PlayerArmHelper.oldClassicSwing(poseStack, arm, this.nt_animation_swing$itemStack, swingProgress, this.nt_animation_swing$equippedProgress);
    }
}
