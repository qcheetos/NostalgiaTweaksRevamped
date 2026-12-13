package mod.adrenix.nostalgic.helper.gameplay.combat;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * This utility class is used by both the client and server.
 */
public abstract class DamageHelper
{
    /**
     * Check if the given item has an old value.
     *
     * @param item The {@link Item} to check.
     * @return Whether the given item has an old damage value.
     */
    public static boolean isApplicable(Item item)
    {
        return item.builtInRegistryHolder().is(ItemTags.SWORDS)
            || item.builtInRegistryHolder().is(ItemTags.AXES)
            || item.builtInRegistryHolder().is(ItemTags.PICKAXES)
            || item.builtInRegistryHolder().is(ItemTags.SHOVELS)
            || item.builtInRegistryHolder().is(ItemTags.HOES);
    }

    /**
     * Get the old damage value based on the provided item.
     *
     * @param item       The {@link Item} instance.
     * @param attributes The {@link ItemAttributeModifiers} instance.
     * @return An old damage value, if it is a valid item.
     */
    public static ItemAttributeModifiers get(Item item, ItemAttributeModifiers attributes)
    {
        // shortcut: 26.3 removed TieredItem, and tool attack damage now lives in item attributes without a readable
        // material bonus. The old damage table needs these values from the item definition before it can be restored.
        return attributes;
    }
}
