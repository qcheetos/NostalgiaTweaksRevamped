package mod.adrenix.nostalgic.mixin.duck;

/**
 * Stores the ghast charge ticks on the render state so the squish animation can be applied during the scale step.
 */
public interface GhastSquish
{
    void nt$setChargeTicks(float chargeTicks);

    float nt$getChargeTicks();
}
