package mod.adrenix.nostalgic.mixin.duck.impl;

import mod.adrenix.nostalgic.mixin.duck.SwingResetter;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LivingEntity.class)
public abstract class LivingEntityImpl implements SwingResetter
{
    @Shadow private LivingEntity.SwingState swingState;

    @Override
    public void nt$resetSwing()
    {
        ((SwingResetter) this.swingState).nt$resetSwing();
    }
}
