package mod.adrenix.nostalgic.mixin.tweak.animation.held_item;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mod.adrenix.nostalgic.helper.animation.HeldItemHelper;
import mod.adrenix.nostalgic.mixin.duck.SlotTracker;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import mod.adrenix.nostalgic.tweak.config.ModTweak;
import mod.adrenix.nostalgic.util.common.data.Holder;
import mod.adrenix.nostalgic.util.common.data.NumberHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItems.class)
public abstract class FirstPersonHandsAndItemsMixin
{
    /* Shadows */

    @Shadow private ItemStack mainHandItem;
    @Shadow private ItemStack offHandItem;
    @Shadow private float mainHandHeight;

    /* Injections */

    /**
     * Forces the attack strength to be 1.0F when the cooldown animation is disabled. 26.3 uses the item swap scale for
     * the first person hand height instead of the attack strength scale.
     */
    @ModifyExpressionValue(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F"
        )
    )
    private float nt_held_item$getItemSwapScale(float scale)
    {
        return AnimationTweak.OLD_ITEM_COOLDOWN.get() ? 1.0F : scale;
    }

    /**
     * Stops the vanilla code from instantly replacing the visible main hand item, which lets the old reequip logic keep
     * track of the last held item. 26.3 moved this check into a helper method that also accounts for swap animations.
     */
    @ModifyExpressionValue(
        method = "tick",
        at = @At(
            value = "INVOKE",
            ordinal = 0,
            target = "Lnet/minecraft/client/player/FirstPersonHandsAndItems;shouldInstantlyReplaceVisibleItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/player/LocalPlayer;)Z"
        )
    )
    private boolean nt_held_item$shouldInstantlyReplaceMainHand(boolean shouldReplace)
    {
        return !AnimationTweak.OLD_ITEM_REEQUIP.get() && shouldReplace;
    }

    /**
     * Simulate the old item reequip logic and animation. 26.3 kept the same clamp order as 2.x, so the injection point
     * stays at the fourth clamp call in the tick method.
     */
    @Inject(
        method = "tick",
        at = @At(
            ordinal = 3,
            value = "INVOKE",
            target = "Lnet/minecraft/util/Mth;clamp(FFF)F"
        )
    )
    private void nt_held_item$onItemInHandTick(LocalPlayer player, CallbackInfo callback)
    {
        if (!ModTweak.ENABLED.get())
            return;

        Holder<ItemStack> handItem = Holder.create(this.mainHandItem);
        NumberHolder<Float> handHeight = NumberHolder.create(this.mainHandHeight);

        HeldItemHelper.oldReequipLogic(handItem, handHeight);

        this.mainHandItem = handItem.get();
        this.mainHandHeight = handHeight.get();
    }

    /**
     * Prevents the addition assignment operator from incrementing the main hand height.
     */
    @ModifyArg(
        index = 0,
        method = "tick",
        at = @At(
            ordinal = 2,
            value = "INVOKE",
            target = "Lnet/minecraft/util/Mth;clamp(FFF)F"
        )
    )
    private float nt_held_item$onIncreaseMainHand(float current)
    {
        return AnimationTweak.OLD_ITEM_REEQUIP.get() ? 0.0F : current;
    }

    /**
     * Prevents the off-hand from reequipping when only the stack size changes.
     */
    @ModifyArg(
        index = 0,
        method = "tick",
        at = @At(
            ordinal = 3,
            value = "INVOKE",
            target = "Lnet/minecraft/util/Mth;clamp(FFF)F"
        )
    )
    private float nt_held_item$onIncreaseOffHand(float current)
    {
        LocalPlayer player = Minecraft.getInstance().player;

        if (!AnimationTweak.OLD_ITEM_REEQUIP.get() || player == null)
            return current;

        ItemStack offHandStack = player.getOffhandItem();

        if (this.offHandItem.is(offHandStack.getItem()) && this.offHandItem.getCount() != offHandStack.getCount())
            return 0.0F;

        return current;
    }

    /**
     * Prevents the flashing of the previously held item when the player pulls the held item out of their main hand.
     * 26.3 copies the renderer held stack into the render state before building the item model, so the last held item
     * is substituted at the field read instead of at the arm render method.
     */
    @ModifyExpressionValue(
        method = "extractRenderState",
        at = @At(
            value = "FIELD",
            opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/client/player/FirstPersonHandsAndItems;mainHandItem:Lnet/minecraft/world/item/ItemStack;"
        )
    )
    private ItemStack nt_held_item$changeRendererItemStack(ItemStack itemStack)
    {
        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null)
            return itemStack;

        return HeldItemHelper.getLastHeldItem(itemStack, this.mainHandItem, player.getMainHandItem(), (SlotTracker) player);
    }
}
