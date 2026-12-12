package mod.adrenix.nostalgic.fabric.event.listener.client;

import mod.adrenix.nostalgic.client.ClientKeyMapping;
import mod.adrenix.nostalgic.event.callback.client.TickEventCallbacks;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

public abstract class TickEventListeners {
    public static void register() {
        KeyBindingHelper.registerKeyBinding(ClientKeyMapping.CONFIG_KEY);
        KeyBindingHelper.registerKeyBinding(ClientKeyMapping.FOG_KEY);
        KeyBindingHelper.registerKeyBinding(ClientKeyMapping.STOP_SONG_KEY);
        KeyBindingHelper.registerKeyBinding(ClientKeyMapping.NEXT_SONG_KEY);

        ClientTickEvents.START_CLIENT_TICK.register(TickEventCallbacks::onPreTick);
        ClientTickEvents.END_CLIENT_TICK.register(ClientKeyMapping::tick);
    }
}
