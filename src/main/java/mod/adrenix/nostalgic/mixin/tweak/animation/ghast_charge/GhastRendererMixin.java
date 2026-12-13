package mod.adrenix.nostalgic.mixin.tweak.animation.ghast_charge;

import mod.adrenix.nostalgic.mixin.duck.GhastCounter;
import mod.adrenix.nostalgic.mixin.duck.GhastSquish;
import net.minecraft.client.renderer.entity.GhastRenderer;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import net.minecraft.world.entity.monster.Ghast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GhastRenderer.class)
public abstract class GhastRendererMixin
{
    /**
     * Stores the old ghast charge ticks on the render state. 26.3 dropped the ghast scale override, so the value is
     * captured here and used by the living entity renderer scale hook.
     */
    @Inject(
        method = "extractRenderState",
        at = @At("TAIL")
    )
    private void nt_ghast_charge$storeChargeTicks(Ghast ghast, GhastRenderState state, float partialTick, CallbackInfo callback)
    {
        float chargeTicks = ((GhastCounter) ghast).nt$getAttackCounter() + (ghast.isAlive() ? partialTick : 0.0F);

        ((GhastSquish) state).nt$setChargeTicks(chargeTicks);
    }
}
