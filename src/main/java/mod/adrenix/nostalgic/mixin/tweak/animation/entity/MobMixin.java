package mod.adrenix.nostalgic.mixin.tweak.animation.entity;

import mod.adrenix.nostalgic.mixin.access.BodyRotationControlAccess;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity
{
    /* Shadows */

    @Shadow @Final private BodyRotationControl bodyRotationControl;

    /* Fake Constructor */

    protected MobMixin(EntityType<? extends LivingEntity> entityType, Level level)
    {
        super(entityType, level);
    }

    /* Injections */

    /**
     * Simulates the old mob head and body rotation movement by invoking the vanilla body control, then the super of
     * {@code tickHeadTurn}, and finally checking head and body bounds as necessary.
     */
    @Inject(
        method = "tickHeadTurn",
        at = @At("HEAD"),
        cancellable = true
    )
    private void nt_animation_entity$modifyLivingTickHeadTurn(float yBodyRotT, CallbackInfo callback)
    {
        if (!AnimationTweak.OLD_MOB_HEAD_BODY_TURN.get())
            return;

        this.bodyRotationControl.clientTick();
        super.tickHeadTurn(yBodyRotT);

        BodyRotationControlAccess bodyRotationControl = (BodyRotationControlAccess) this.bodyRotationControl;

        if (bodyRotationControl.nt$isMoving())
            bodyRotationControl.nt$rotateHeadIfNecessary();
        else if (bodyRotationControl.nt$notCarryingMobPassengers())
            bodyRotationControl.nt$rotateBodyIfNecessary();

        callback.cancel();
    }
}
