package mod.adrenix.nostalgic.mixin.duck.impl;

import mod.adrenix.nostalgic.mixin.duck.SwingResetter;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.minecraft.world.entity.LivingEntity$SwingState")
public abstract class SwingStateImpl implements SwingResetter
{
    @Shadow private LivingEntity.SwingDescription currentSwing;
    @Shadow private int ticks;
    @Shadow private float oldAnimation;
    @Shadow private float animation;

    @Override
    public void nt$resetSwing()
    {
        this.currentSwing = null;
        this.ticks = 0;
        this.oldAnimation = 0.0F;
        this.animation = 0.0F;
    }
}
