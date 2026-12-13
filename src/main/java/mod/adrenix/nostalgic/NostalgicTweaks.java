package mod.adrenix.nostalgic;

import mod.adrenix.nostalgic.services.NostalgicServices;
import mod.adrenix.nostalgic.util.common.log.ModLogger;

public class NostalgicTweaks {
    /**
     * This is the mod's unique identifier. This should never change. If a change is required, then it is important that
     * mod developers using our API are properly informed of the change.
     */
    public static final String MOD_ID = "nostalgic_tweaks";

    /**
     * This is the mod's display name. This can change, but should not be required since it closely resembles the mod's
     * unique identifier.
     */
    public static final String MOD_NAME = "Nostalgic Tweaks";

    /**
     * This is a unique logger instance. It will change the output visible in the debugging console and in a player's
     * runtime console.
     */
    public static final ModLogger LOGGER = new ModLogger(MOD_NAME);

    /* State */

    private static boolean initialized = false;

    /**
     * @return Whether the mod has not finished initializing its configuration yet.
     */
    public static boolean isMixinEarly() {
        return !initialized;
    }

    /**
     * Marks the mod configuration as initialized.
     */
    public static void initialize() {
        initialized = true;
    }

    /**
     * Check if the logger is in debug mode.
     *
     * @return Whether the internal mod logger is in debugging mode.
     */
    public static boolean isDebugging() {
        return LOGGER.isDebugMode();
    }

    /**
     * @return Whether the game is running in a development environment.
     */
    public static boolean isDeveloping() {
        return NostalgicServices.PLATFORM.isDevEnvironment();
    }
    /**
     * @return Whether the game is running on the client.
     */
    public static boolean isClient() {
        return NostalgicServices.PLATFORM.isClient();
    }

    /**
     * @return Whether the game is running on a dedicated server.
     */
    public static boolean isServer() {
        return !isClient();
    }

    /**
     * Networking is not ported, so a local connection always counts as verified.
     */
    public static boolean isNetworkVerified() {
        return true;
    }

    /**
     * The mod no longer ships a Forge build.
     */
    public static boolean isForge() {
        return false;
    }
}