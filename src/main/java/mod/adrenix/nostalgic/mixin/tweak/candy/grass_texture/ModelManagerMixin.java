package mod.adrenix.nostalgic.mixin.tweak.candy.grass_texture;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mod.adrenix.nostalgic.NostalgicTweaks;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Mixin(ModelManager.class)
public abstract class ModelManagerMixin
{
    /**
     * Dynamically changes the block model location for the vanilla grass block. 26.3 loads every model file into a map
     * before discovery, so the nostalgic model replaces the vanilla entry instead of remapping the model identifier at
     * load time.
     */
    @ModifyReturnValue(
        method = "loadBlockModels",
        at = @At("RETURN")
    )
    private static CompletableFuture<Map<Identifier, UnbakedModel>> nt_grass_texture$modifyBlockModels(CompletableFuture<Map<Identifier, UnbakedModel>> models)
    {
        boolean isGraphicsFast = Minecraft.getInstance().options.graphicsPreset().get() == GraphicsPreset.FAST;
        boolean isFastGrass = CandyTweak.OLD_FAST_GRASS_TEXTURE.get() && isGraphicsFast;
        boolean isOldGrass = CandyTweak.OLD_GRASS_SIDE_TEXTURE.get() || isFastGrass;

        if (!isOldGrass)
            return models;

        return models.thenApply(modelMap -> {
            Identifier vanilla = Identifier.withDefaultNamespace("block/grass_block");
            Identifier nostalgic = Identifier.fromNamespaceAndPath(NostalgicTweaks.MOD_ID, "block/grass_block");
            UnbakedModel nostalgicModel = modelMap.get(nostalgic);

            if (nostalgicModel == null)
                return modelMap;

            Map<Identifier, UnbakedModel> result = new HashMap<>(modelMap);

            result.put(vanilla, nostalgicModel);

            return result;
        });
    }
}
