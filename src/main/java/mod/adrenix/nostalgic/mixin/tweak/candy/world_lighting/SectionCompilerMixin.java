package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SectionCompiler.class)
public abstract class SectionCompilerMixin
{
    /**
     * Overrides the game's smooth lighting video setting when a chunk section is compiled. This is useful for config
     * presets that are simulating older versions of the game that did not have smooth lighting, such as alpha and
     * classic. The 2.x mixin replaced the static {@code Minecraft#useAmbientOcclusion} result; 26.3 passes that boolean
     * into the section compiler, so it is replaced there while the saved option stays untouched. This tweak was
     * originally contributed by Xenthio.
     */
    @ModifyVariable(
        method = "<init>",
        at = @At("HEAD"),
        argsOnly = true,
        index = 1
    )
    private static boolean nt_world_lighting$disableSmoothLighting(boolean ambientOcclusion)
    {
        return !CandyTweak.DISABLE_SMOOTH_LIGHTING.get() && ambientOcclusion;
    }
}
