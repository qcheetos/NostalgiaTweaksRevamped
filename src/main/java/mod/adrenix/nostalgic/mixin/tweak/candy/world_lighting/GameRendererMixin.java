package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.CardinalLighting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin
{
    /**
     * Uses the overworld diffuse lighting in the nether when the old nether lighting tweak is enabled. The 2.x mixin
     * replaced the nether diffuse light vectors inside {@code Lighting#setupNetherLevel}; 26.3 selects those vectors
     * from the cardinal lighting type, so the type is replaced instead.
     */
    @ModifyExpressionValue(
        method = "setLevel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/dimension/DimensionType;cardinalLightType()Lnet/minecraft/world/level/CardinalLighting$Type;"
        )
    )
    private CardinalLighting.Type nt_world_lighting$modifyNetherDiffuseLighting(CardinalLighting.Type type, ClientLevel level)
    {
        if (level != null && level.dimensionType().cardinalLightType() == CardinalLighting.Type.NETHER && CandyTweak.OLD_NETHER_LIGHTING.get())
            return CardinalLighting.Type.DEFAULT;

        return type;
    }

}
