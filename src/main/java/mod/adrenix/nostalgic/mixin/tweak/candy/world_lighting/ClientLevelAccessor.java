package mod.adrenix.nostalgic.mixin.tweak.candy.world_lighting;

import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClientLevel.class)
public interface ClientLevelAccessor
{
    /**
     * @return The private lightning flash timer of the client level.
     */
    @Invoker("getSkyFlashTime")
    int nt_world_lighting$getSkyFlashTime();
}
