package mod.adrenix.nostalgic.util.common.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import mod.adrenix.nostalgic.util.client.GameUtil;
import mod.adrenix.nostalgic.util.common.annotation.PublicAPI;
import mod.adrenix.nostalgic.util.server.ServerUtil;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public abstract class LevelUtil
{
    /**
     * Get a common {@link Level} instance for the overworld.
     *
     * @return A {@link Level} instance, if it is available.
     */
    @Nullable
    @PublicAPI
    public static Level getOverworld()
    {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
            return GameUtil.getOverworldLevel();

        return ServerUtil.getOverworldLevel();
    }
}
