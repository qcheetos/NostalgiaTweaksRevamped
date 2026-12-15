package mod.adrenix.nostalgic.mixin.tweak.candy.chest_block;

import mod.adrenix.nostalgic.helper.candy.block.ChestResourceManager;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BlockStateModelLoader.class)
public abstract class BlockStateModelLoaderMixin
{
    /**
     * Dynamically changes the block state definition resources for the vanilla chests. 26.3 lists every block state
     * resource before discovery, so the nostalgic resource is supplied from the resource manager instead of remapping
     * the identifier the 2.x loader asked for.
     */
    @ModifyVariable(
        method = "loadBlockStates",
        at = @At("HEAD"),
        argsOnly = true
    )
    private static ResourceManager nt_chest_block$modifyBlockStateResources(ResourceManager manager)
    {
        return ChestResourceManager.forBlockStates(manager);
    }
}
