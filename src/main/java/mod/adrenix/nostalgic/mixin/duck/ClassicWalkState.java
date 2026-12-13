package mod.adrenix.nostalgic.mixin.duck;

/**
 * Carries the 2.x classic walk animation values from the entity render state extraction to the renderer.
 */
public interface ClassicWalkState
{
    void nt$setClassicWalk(float animStep, float run);

    boolean nt$hasClassicWalk();

    float nt$getClassicAnimStep();

    float nt$getClassicRun();
}
