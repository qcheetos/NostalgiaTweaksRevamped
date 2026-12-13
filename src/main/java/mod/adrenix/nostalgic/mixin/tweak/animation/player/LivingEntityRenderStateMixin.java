package mod.adrenix.nostalgic.mixin.tweak.animation.player;

import mod.adrenix.nostalgic.mixin.duck.ClassicWalkState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements ClassicWalkState
{
    /* Unique */

    @Unique private float nt$classicAnimStep;
    @Unique private float nt$classicRun;
    @Unique private boolean nt$hasClassicWalk;

    /* Classic Walk State */

    @Override
    public void nt$setClassicWalk(float animStep, float run)
    {
        this.nt$classicAnimStep = animStep;
        this.nt$classicRun = run;
        this.nt$hasClassicWalk = true;
    }

    @Override
    public boolean nt$hasClassicWalk()
    {
        return this.nt$hasClassicWalk;
    }

    @Override
    public float nt$getClassicAnimStep()
    {
        return this.nt$classicAnimStep;
    }

    @Override
    public float nt$getClassicRun()
    {
        return this.nt$classicRun;
    }
}
