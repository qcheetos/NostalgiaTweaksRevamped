package mod.adrenix.nostalgic.helper.gameplay;

import mod.adrenix.nostalgic.tweak.config.GameplayTweak;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.level.block.state.BlockState;

/**
 * This utility class is used by both the client and server.
 */
public abstract class InteractionHelper
{
    /**
     * Check if the given item should not be capable of being used.
     *
     * @param item       The {@link Item} being used.
     * @param blockState The {@link BlockState} being interacted with.
     * @return Whether the item trying to be used should not be usable.
     */
    public static boolean shouldNotUseItem(Item item, BlockState blockState)
    {
        Holder<BlockTransformer> transformer = item.getDefaultInstance().get(DataComponents.BLOCK_TRANSFORMER);

        if (transformer == null)
            return false;

        if (GameplayTweak.DISABLE_SHOVEL_PATHING.get() && transformer.is(BlockTransformers.SHOVEL))
            return true;

        return GameplayTweak.DISABLE_AXE_STRIPPING.get() && transformer.is(BlockTransformers.AXE);
    }
}
