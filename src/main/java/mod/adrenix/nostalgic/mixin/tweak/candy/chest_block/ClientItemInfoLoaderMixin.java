package mod.adrenix.nostalgic.mixin.tweak.candy.chest_block;

import mod.adrenix.nostalgic.helper.candy.block.ChestResourceManager;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientItemInfoLoader.class)
public abstract class ClientItemInfoLoaderMixin
{
    /**
     * Dynamically changes the item model definition resources for the vanilla chests. 26.3 generates the chest item
     * models, so the item definition resource is replaced instead of the item model JSON the 2.x loader remapped.
     */
    @ModifyVariable(
        method = "scheduleLoad",
        at = @At("HEAD"),
        argsOnly = true
    )
    private static ResourceManager nt_chest_block$modifyItemModelResources(ResourceManager manager)
    {
        return ChestResourceManager.forItems(manager);
    }
}
