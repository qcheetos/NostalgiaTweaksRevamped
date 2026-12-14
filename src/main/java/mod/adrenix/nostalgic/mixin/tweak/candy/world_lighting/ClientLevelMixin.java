package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.CardinalLighting;
import mod.adrenix.nostalgic.util.client.GameUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin
{
    /**
     * Brings back the old nether shading by using the overworld cardinal lighting values in the nether. The 2.x mixin
     * made the client level think it was shading a non-constant ambient light dimension; 26.3 resolves that through
     * the cardinal lighting record, so the overworld values are returned instead.
     */
    @ModifyReturnValue(
        method = "cardinalLighting",
        at = @At("RETURN")
    )
    private CardinalLighting nt_world_lighting$modifyNetherShading(CardinalLighting cardinalLighting)
    {
        if (GameUtil.isInNether() && CandyTweak.OLD_NETHER_LIGHTING.get())
            return CardinalLighting.DEFAULT;

        return cardinalLighting;
    }
}
