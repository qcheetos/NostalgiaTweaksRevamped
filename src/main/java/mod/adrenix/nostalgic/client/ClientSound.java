package mod.adrenix.nostalgic.client;

import mod.adrenix.nostalgic.util.common.LocateResource;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public abstract class ClientSound
{
    /* Sounds */

    private static final Identifier BLANK_LOCATION = LocateResource.mod("blank");
    private static final Identifier PLAYER_HURT_LOCATION = LocateResource.mod("entity.player.hurt");
    private static final Identifier MUSIC_ALPHA_LOCATION = LocateResource.mod("music.gameplay.alpha");
    private static final Identifier MUSIC_MENU_BETA_LOCATION = LocateResource.mod("music.menu.beta");
    private static final Identifier MUSIC_MENU_BLENDED_LOCATION = LocateResource.mod("music.menu.blended");
    private static final Identifier MUSIC_CREATIVE_BETA_LOCATION = LocateResource.mod("music.creative.beta");
    private static final Identifier MUSIC_CREATIVE_BLENDED_LOCATION = LocateResource.mod("music.creative.blended");

    public static final SoundEvent BLANK = register(BLANK_LOCATION);
    public static final SoundEvent PLAYER_HURT = register(PLAYER_HURT_LOCATION);
    public static final SoundEvent MUSIC_ALPHA = register(MUSIC_ALPHA_LOCATION);
    public static final SoundEvent MUSIC_MENU_BETA = register(MUSIC_MENU_BETA_LOCATION);
    public static final SoundEvent MUSIC_MENU_BLENDED = register(MUSIC_MENU_BLENDED_LOCATION);
    public static final SoundEvent MUSIC_CREATIVE_BETA = register(MUSIC_CREATIVE_BETA_LOCATION);
    public static final SoundEvent MUSIC_CREATIVE_BLENDED = register(MUSIC_CREATIVE_BLENDED_LOCATION);

    /* Methods */

    private static SoundEvent register(Identifier location)
    {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, location, SoundEvent.createVariableRangeEvent(location));
    }
}
