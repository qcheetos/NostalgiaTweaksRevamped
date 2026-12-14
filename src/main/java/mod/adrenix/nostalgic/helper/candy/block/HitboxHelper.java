package mod.adrenix.nostalgic.helper.candy.block;

import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

/**
 * This utility class is used only by the client.
 */
public abstract class HitboxHelper
{
    /**
     * Get the correct hitbox voxel shape for the given block.
     *
     * @param original The original {@link VoxelShape} the block uses.
     * @param block    The {@link Block} to check if it uses an old outline.
     * @return A new {@link VoxelShape} instance or the given original.
     */
    public static VoxelShape getShape(VoxelShape original, Block block)
    {
        boolean isFullChest = ChestHelper.isOld(block);
        boolean isFullOutline = CandyTweak.FULL_BLOCK_OUTLINES.get().containsBlock(block);
        boolean isFullCollision = CandyTweak.FULL_BLOCK_COLLISIONS.get().containsBlock(block);
        boolean isFullEnderChest = CandyTweak.FULL_ENDER_CHEST_HITBOX.get() && block instanceof EnderChestBlock;

        if (isFullChest || isFullOutline || isFullCollision || isFullEnderChest)
            return Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);

        return original;
    }

    /**
     * Build the vertices for a hitbox overlay.
     *
     * @param matrix The position {@link Matrix4f}.
     * @param shape  The {@link VoxelShape} of the hitbox.
     * @param rx     The x-coordinate relative from the camera to the block.
     * @param ry     The y-coordinate relative from the camera to the block.
     * @param rz     The z-coordinate relative from the camera to the block.
     */
    public static void renderOverlay(Matrix4f matrix, VoxelShape shape, double rx, double ry, double rz)
    {
        // shortcut: 26.3 removed the immediate-mode BufferBuilder path this overlay used, so the tinted block
        // overlay is not drawn. Re-implement with the renderpearl pipeline when the world render mixin is ported.
    }
}
