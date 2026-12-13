package mod.adrenix.nostalgic.client;

import com.mojang.blaze3d.platform.InputConstants;
import mod.adrenix.nostalgic.client.gui.screen.home.HomeScreen;
import mod.adrenix.nostalgic.mixin.access.MusicManagerAccess;
import mod.adrenix.nostalgic.tweak.gui.KeybindingId;
import mod.adrenix.nostalgic.util.common.ClassUtil;
import mod.adrenix.nostalgic.util.common.lang.Lang;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;

/**
 * Key mappings used by the mod. They are registered by the Fabric platform module.
 */
public abstract class ClientKeyMapping
{
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nostalgic_tweaks", "main"));

    /**
     * The config key, when pressed, opens the mod's configuration user interface.
     */
    public static final KeyMapping CONFIG_KEY = new KeyMapping(Lang.Binding.OPEN_CONFIG.getString(), InputConstants.KEY_O, CATEGORY);

    /**
     * The fog key, when pressed, toggles the game's rendering distance. The value is changed by the old predefined
     * rendering distances used before the game switched to a slider.
     */
    public static final KeyMapping FOG_KEY = new KeyMapping(Lang.Binding.TOGGLE_FOG.getString(), InputConstants.UNKNOWN.getValue(), CATEGORY);

    /**
     * The next song key, when pressed, stops the current song and disables the next song delay.
     */
    public static final KeyMapping NEXT_SONG_KEY = new KeyMapping(Lang.Binding.NEXT_SONG.getString(), InputConstants.UNKNOWN.getValue(), CATEGORY);

    /**
     * The stop song key, when pressed, stops the current song if it is playing.
     */
    public static final KeyMapping STOP_SONG_KEY = new KeyMapping(Lang.Binding.STOP_SONG.getString(), InputConstants.UNKNOWN.getValue(), CATEGORY);

    /**
     * Get a key mapping based on the given {@link KeybindingId}.
     *
     * @param id A {@link KeybindingId} enumeration.
     * @return A {@link KeyMapping} that is linked to the given key type.
     */
    public static KeyMapping getFromId(KeybindingId id)
    {
        return switch (id)
        {
            case CONFIG -> CONFIG_KEY;
            case FOG -> FOG_KEY;
            case NEXT_SONG -> NEXT_SONG_KEY;
            case STOP_SONG -> STOP_SONG_KEY;
        };
    }

    /**
     * Handles the mod's key mappings. Called once per client tick.
     *
     * @param minecraft The Minecraft client instance.
     */
    public static void tick(Minecraft minecraft)
    {
        while (CONFIG_KEY.consumeClick())
            gotoSettingsIfPossible(minecraft);

        while (FOG_KEY.consumeClick())
            cycleRenderDistance(minecraft);

        while (STOP_SONG_KEY.consumeClick())
            stopCurrentSong(minecraft);

        while (NEXT_SONG_KEY.consumeClick())
            playNewSong(minecraft);
    }

    /**
     * This method provides instructions for the mod to perform after the settings screen mapping key is pressed.
     */
    private static void gotoSettingsIfPossible(Minecraft minecraft)
    {
        if (minecraft.gui.screen() != null && ClassUtil.isNotInstanceOf(minecraft.gui.screen(), TitleScreen.class))
            return;

        minecraft.gui.setScreen(new HomeScreen(minecraft.gui.screen(), true));
    }

    /**
     * This method cycles the game's render distance after the toggle fog mapping key is pressed. The player must be in
     * a level for a cycle to take effect.
     */
    private static void cycleRenderDistance(Minecraft minecraft)
    {
        if (minecraft.level != null)
        {
            int distance = minecraft.options.renderDistance().get();

            if (distance >= 16)
                minecraft.options.renderDistance().set(8);
            else if (distance >= 8)
                minecraft.options.renderDistance().set(4);
            else if (distance >= 4)
                minecraft.options.renderDistance().set(2);
            else if (distance >= 2)
                minecraft.options.renderDistance().set(16);

            minecraft.options.save();
        }
    }

    /**
     * This method stops the current music if it is playing.
     */
    private static void stopCurrentSong(Minecraft minecraft)
    {
        minecraft.getMusicManager().stopPlaying();
    }

    /**
     * This method stops the current music if it is playing and then resets the next song delay so that on the next tick
     * new music plays.
     */
    private static void playNewSong(Minecraft minecraft)
    {
        minecraft.getMusicManager().stopPlaying();
        ((MusicManagerAccess) minecraft.getMusicManager()).nt$setNextSongDelay(0);
    }
}
