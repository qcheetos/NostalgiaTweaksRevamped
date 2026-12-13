package mod.adrenix.nostalgic.mixin.duck.impl;

import mod.adrenix.nostalgic.mixin.duck.GhastSquish;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GhastRenderState.class)
public abstract class GhastRenderStateImpl implements GhastSquish
{
    @Unique private float nt$chargeTicks = 0.0F;

    @Override
    public void nt$setChargeTicks(float chargeTicks)
    {
        this.nt$chargeTicks = chargeTicks;
    }

    @Override
    public float nt$getChargeTicks()
    {
        return this.nt$chargeTicks;
    }
}
