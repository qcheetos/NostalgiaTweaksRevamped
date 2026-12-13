package mod.adrenix.nostalgic.helper.candy;

import mod.adrenix.nostalgic.client.gui.screen.home.overlay.supporter.SupporterOverlay;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.network.chat.Component;

/**
 * This utility class is used only by the client.
 */
public abstract class SupporterRenderer
{
    /**
     * Check if the given display name is a mod supporter. If the supporter tag tweak is disabled, then no supporter
     * effects will be rendered.
     *
     * @param displayName The display name {@link Component} instance to check.
     * @return Whether the given name is a mod supporter.
     */
    public static boolean isSupporter(Component displayName)
    {
        if (!CandyTweak.SUPPORTER_TAGS.get())
            return false;

        for (String name : SupporterOverlay.getNameKeys())
        {
            if (name.equals(displayName.getString()))
                return true;
        }

        return false;
    }

    /**
     * Check if the given display name is <b color=red>not</b> a mod supporter.
     *
     * @param displayName The display name {@link Component} instance to check.
     * @return Whether the given name is not a mod supporter.
     */
    public static boolean isNotSupporter(Component displayName)
    {
        return !isSupporter(displayName);
    }

    // shortcut: the 2.x name tag badge renderer built custom RenderTypes that no longer exist in 26.3. Badge and
    // rainbow rendering are pending a rewrite on the new font batch API.
}
