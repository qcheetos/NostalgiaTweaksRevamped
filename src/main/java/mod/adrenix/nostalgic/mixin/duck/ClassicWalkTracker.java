package mod.adrenix.nostalgic.mixin.duck;

/**
 * Tracks the legacy walk animation values that the 2.x classic walk bobbing reads. Minecraft 26.3 removed the
 * {@code animStep} and {@code run} fields from living entities, so the 2.x values are rebuilt here.
 */
public interface ClassicWalkTracker
{
    float nt$getClassicAnimStep();

    float nt$getClassicAnimStepO();

    float nt$getClassicRun();

    float nt$getClassicRunO();
}
