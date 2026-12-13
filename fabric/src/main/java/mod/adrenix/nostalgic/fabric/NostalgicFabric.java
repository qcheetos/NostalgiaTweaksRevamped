package mod.adrenix.nostalgic.fabric;

import mod.adrenix.nostalgic.config.cache.ConfigCache;
import mod.adrenix.nostalgic.fabric.event.listener.client.GuiEventListeners;
import mod.adrenix.nostalgic.fabric.event.listener.client.TickEventListeners;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class NostalgicFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            ConfigCache.initClient();
            GuiEventListeners.register();
            TickEventListeners.register();
        } else {
            ConfigCache.initServer();
        }
    }
}
