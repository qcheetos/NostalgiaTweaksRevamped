package mod.adrenix.nostalgic.mixin.tweak.animation.boat;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import mod.adrenix.nostalgic.tweak.config.AnimationTweak;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.boat.AbstractBoatModel;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractBoatModel.class)
public abstract class AbstractBoatModelMixin
{
    /* Shadows */

    @Shadow @Final private ModelPart leftPaddle;
    @Shadow @Final private ModelPart rightPaddle;

    /* Injections */

    /**
     * Prevents the boat rowing animation and hides both paddles. 26.3 moved the paddle animation into
     * {@code AbstractBoatModel}, which is shared by boats and rafts.
     */
    @WrapWithCondition(
        method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/BoatRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/object/boat/AbstractBoatModel;animatePaddle(FILnet/minecraft/client/model/geom/ModelPart;)V"
        )
    )
    private boolean nt_animation_boat$shouldShowPaddleAnimation(float time, int side, ModelPart paddle, BoatRenderState state)
    {
        boolean hide = AnimationTweak.HIDE_BOAT_ROWING.get();

        this.leftPaddle.visible = !hide;
        this.rightPaddle.visible = !hide;

        return !hide;
    }
}
