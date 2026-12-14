package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import net.minecraft.client.RotatingSectionStorage;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ViewArea.class)
public interface ViewAreaAccessor
{
    /**
     * @return The section storage of the view area.
     */
    @Accessor("sections")
    RotatingSectionStorage<SectionRenderDispatcher.RenderSection> nt_world_lighting$getSections();
}
