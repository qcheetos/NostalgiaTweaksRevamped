package mod.adrenix.nostalgic.mixin.tweak.candy.block_hitbox;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mod.adrenix.nostalgic.NostalgicTweaks;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin
{
    /* Shadows */

    @Shadow
    public abstract Block getBlock();

    /* Injections */

    /**
     * Setting a collision voxel shape to a full block allows players to stand on their custom full blocks properly.
     * Because this changes a block's behavior, the client must get permission from the server to use this tweak.
     */
    @ModifyReturnValue(
        method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
        at = @At("RETURN")
    )
    private VoxelShape nt_block_hitbox$modifyCollisionShape(VoxelShape voxelShape)
    {
        if (NostalgicTweaks.isMixinEarly())
            return voxelShape;

        Block block = this.getBlock();

        /*
         * Port-only tweak: gives the ender chest a full collision shape without needing it in the listing. It is
         * checked before the server permission flag because this is an explicit, per-block switch.
         */
        if (CandyTweak.FULL_ENDER_CHEST_HITBOX.get() && block instanceof EnderChestBlock)
            return Shapes.block();

        if (!CandyTweak.APPLY_FULL_BLOCK_COLLISIONS.get())
            return voxelShape;

        if (CandyTweak.FULL_BLOCK_COLLISIONS.get().containsBlock(block))
            return Shapes.block();

        return voxelShape;
    }
}
