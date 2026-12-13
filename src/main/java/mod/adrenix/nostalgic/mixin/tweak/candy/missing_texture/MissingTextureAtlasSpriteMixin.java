package mod.adrenix.nostalgic.mixin.tweak.candy.missing_texture;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.platform.NativeImage;
import mod.adrenix.nostalgic.NostalgicTweaks;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import mod.adrenix.nostalgic.tweak.enums.MissingTexture;
import mod.adrenix.nostalgic.util.common.asset.TextureLocation;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Old missing texture tweak was originally contributed by forkiesassds on GitHub.
 */
@Mixin(MissingTextureAtlasSprite.class)
public abstract class MissingTextureAtlasSpriteMixin
{
    /* Injections */

    /**
     * Instructions for changing the missing texture image.
     */
    @ModifyReturnValue(
        method = "generateMissingImage(II)Lcom/mojang/blaze3d/platform/NativeImage;",
        at = @At("RETURN")
    )
    private static NativeImage nt_missing_texture$modifyMissingImage(NativeImage nativeImage)
    {
        if (CandyTweak.OLD_MISSING_TEXTURE.get() == MissingTexture.MODERN)
            return nativeImage;

        Optional<NativeImage> image = Optional.empty();

        try
        {
            image = nt_missing_texture$get();
        }
        catch (Exception exception)
        {
            NostalgicTweaks.LOGGER.error("Could not generate missing texture\n%s", exception);
        }

        return image.orElse(nativeImage);
    }

    /**
     * Changes the sprite dimensions for the missing texture image. This is important since not changing sprite
     * dimensions will cause visual issues for modified textures.
     */
    @ModifyExpressionValue(
        method = "create",
        at = @At(
            value = "CONSTANT",
            args = "intValue=16"
        )
    )
    private static int nt_missing_texture$modifyImageDimension(int vanilla)
    {
        return switch (CandyTweak.OLD_MISSING_TEXTURE.get())
        {
            case BETA, R15 -> 64;
            default -> vanilla;
        };
    }

    /**
     * Loads a missing texture image based on the old missing texture tweak.
     *
     * @return An {@link Optional} {@link NativeImage}.
     * @throws Exception If the old missing texture location can't be read.
     */
    @Unique
    private static Optional<NativeImage> nt_missing_texture$get() throws Exception
    {
        String path = switch (CandyTweak.OLD_MISSING_TEXTURE.get())
        {
            case BETA -> TextureLocation.MISSING_BETA;
            case R15 -> TextureLocation.MISSING_1_5;
            case R16_R112 -> TextureLocation.MISSING_1_6_1_12;
            default -> "";
        };

        Path resource = FabricLoader.getInstance()
            .getModContainer(NostalgicTweaks.MOD_ID)
            .flatMap(container -> container.findPath(path))
            .orElse(null);

        if (resource == null)
            return Optional.empty();

        try (InputStream stream = Files.newInputStream(resource))
        {
            return Optional.of(NativeImage.read(stream));
        }
    }
}
