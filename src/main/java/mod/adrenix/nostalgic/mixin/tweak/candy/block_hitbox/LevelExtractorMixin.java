package mod.adrenix.nostalgic.mixin.tweak.candy.block_hitbox;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mod.adrenix.nostalgic.helper.candy.block.HitboxHelper;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin
{
    /* Injections */

    /**
     * Applies the hitbox shape override to the block outline render state. 2.x did this inside the
     * {@code LevelRenderer#renderHitOutline} wrapper; 26.3 builds the outline shape during extraction, so the same
     * {@link HitboxHelper#getShape} call is applied here instead.
     */
    @WrapOperation(
        method = "extractBlockOutline",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
        )
    )
    private VoxelShape nt_block_hitbox_outline$wrapOutlineShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, Operation<VoxelShape> original)
    {
        VoxelShape shape = original.call(state, level, pos, context);

        if (CandyTweak.DISABLE_HITBOX_OVERRIDE.get() || Minecraft.getInstance().options.highContrastBlockOutline().get())
            return shape;

        return HitboxHelper.getShape(shape, state.getBlock());
    }
}
