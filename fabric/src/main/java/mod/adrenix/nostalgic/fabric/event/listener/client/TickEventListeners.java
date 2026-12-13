package mod.adrenix.nostalgic.fabric.event.listener.client;

import mod.adrenix.nostalgic.client.ClientKeyMapping;
import mod.adrenix.nostalgic.event.callback.client.TickEventCallbacks;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

public abstract class TickEventListeners {
    public static void register() {
        KeyMappingHelper.registerKeyMapping(ClientKeyMapping.CONFIG_KEY);
        KeyMappingHelper.registerKeyMapping(ClientKeyMapping.FOG_KEY);
        KeyMappingHelper.registerKeyMapping(ClientKeyMapping.STOP_SONG_KEY);
        KeyMappingHelper.registerKeyMapping(ClientKeyMapping.NEXT_SONG_KEY);

        ClientTickEvents.START_CLIENT_TICK.register(TickEventCallbacks::onPreTick);
        ClientTickEvents.END_CLIENT_TICK.register(ClientKeyMapping::tick);
        ClientTickEvents.END_CLIENT_TICK.register(TickEventCallbacks::onPostTick);
    }
}
