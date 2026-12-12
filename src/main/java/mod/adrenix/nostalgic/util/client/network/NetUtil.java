package mod.adrenix.nostalgic.util.client.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Local-only replacement for the 2.x network utility. Tweak sync between a server and this client is not ported, so
 * singleplayer detection is all that remains.
 */
public abstract class NetUtil {
    private static Minecraft client() {
        return Minecraft.getInstance();
    }

    public static boolean isConnected() {
        ClientPacketListener connection = client().getConnection();
        return connection != null && connection.getConnection().isConnected();
    }

    public static boolean isSingleplayer() {
        return client().hasSingleplayerServer();
    }

    public static boolean isMultiplayer() {
        return isConnected() && !isSingleplayer();
    }

    public static boolean isLocalHost() {
        return isSingleplayer();
    }

    public static boolean isPlayerOp() {
        return client().player != null && client().player.canUseGameMasterBlocks();
    }

    public static boolean isConnectedAndOperator() {
        return isConnected() && isPlayerOp();
    }

    @Nullable
    public static IntegratedServer getIntegratedServer() {
        return client().getSingleplayerServer();
    }

    public static List<String> getIntegratedPlayers() {
        IntegratedServer server = getIntegratedServer();
        return server == null ? List.of() : server.getPlayerList().getPlayers().stream().map(player -> player.getUUID().toString()).toList();
    }

    @Nullable
    public static UUID getPlayerId() {
        return client().player == null ? null : client().player.getUUID();
    }
}
