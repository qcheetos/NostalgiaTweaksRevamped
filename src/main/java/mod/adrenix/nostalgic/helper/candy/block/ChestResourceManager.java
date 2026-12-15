package mod.adrenix.nostalgic.helper.candy.block;

import mod.adrenix.nostalgic.NostalgicTweaks;
import mod.adrenix.nostalgic.tweak.config.CandyTweak;
import mod.adrenix.nostalgic.util.common.CalendarUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Delegating resource manager that swaps the vanilla chest resources for the nostalgic ones. The 2.x implementation
 * remapped the file identifier the model loaders asked for; 26.3 loads every resource into a map before discovery, so
 * the map entries are replaced instead.
 */
public final class ChestResourceManager implements ResourceManager
{
    /* Constants */

    private static final String MINECRAFT = "minecraft";
    private static final String BLOCK_STATES = "blockstates/";
    private static final String ITEMS = "items/";
    private static final String JSON = ".json";

    /* Fields */

    private final ResourceManager delegate;
    private final boolean blockStates;

    private ChestResourceManager(ResourceManager delegate, boolean blockStates)
    {
        this.delegate = delegate;
        this.blockStates = blockStates;
    }

    /* Factories */

    /**
     * Wraps the given resource manager so the chest block state definitions are replaced with the nostalgic ones.
     *
     * @param manager The resource manager to wrap.
     * @return A wrapping resource manager, or the given manager if no old chest tweak is enabled.
     */
    public static ResourceManager forBlockStates(ResourceManager manager)
    {
        return isAnyOldChest() ? new ChestResourceManager(manager, true) : manager;
    }

    /**
     * Wraps the given resource manager so the chest item definitions are replaced with the nostalgic ones.
     *
     * @param manager The resource manager to wrap.
     * @return A wrapping resource manager, or the given manager if no old chest tweak is enabled.
     */
    public static ResourceManager forItems(ResourceManager manager)
    {
        return isAnyOldChest() ? new ChestResourceManager(manager, false) : manager;
    }

    private static boolean isAnyOldChest()
    {
        return CandyTweak.OLD_CHEST.get() || CandyTweak.OLD_ENDER_CHEST.get() || CandyTweak.OLD_TRAPPED_CHEST.get();
    }

    /* Resource Manager */

    @Override
    public Map<Identifier, List<Resource>> listResourceStacks(String directory, ResourceManager.Selector selector)
    {
        Map<Identifier, List<Resource>> resources = new HashMap<>(this.delegate.listResourceStacks(directory, selector));

        if (this.blockStates && directory.equals("blockstates"))
            substituteBlockStates(resources);

        return resources;
    }

    @Override
    public Map<Identifier, Resource> listResources(String directory, ResourceManager.Selector selector)
    {
        Map<Identifier, Resource> resources = new HashMap<>(this.delegate.listResources(directory, selector));

        if (!this.blockStates && directory.equals("items"))
            substituteItems(resources);

        return resources;
    }

    @Override
    public Optional<Resource> getResource(Identifier location)
    {
        return this.delegate.getResource(location);
    }

    @Override
    public List<Resource> getResourceStack(Identifier location)
    {
        return this.delegate.getResourceStack(location);
    }

    @Override
    public Set<String> getNamespaces()
    {
        return this.delegate.getNamespaces();
    }

    @Override
    public Stream<PackResources> listPacks()
    {
        return this.delegate.listPacks();
    }

    /* Substitutions */

    private static void substituteBlockStates(Map<Identifier, List<Resource>> resources)
    {
        String chest = CalendarUtil.isChristmasTime() ? "christmas_chest" : "chest";

        if (CandyTweak.OLD_CHEST.get())
            substitute(resources, BLOCK_STATES + "chest", BLOCK_STATES + chest);

        if (CandyTweak.OLD_ENDER_CHEST.get())
            substitute(resources, BLOCK_STATES + "ender_chest", BLOCK_STATES + "ender_chest");

        if (CandyTweak.OLD_TRAPPED_CHEST.get())
            substitute(resources, BLOCK_STATES + "trapped_chest", BLOCK_STATES + "trapped_chest");
    }

    private static void substituteItems(Map<Identifier, Resource> resources)
    {
        String chest = CalendarUtil.isChristmasTime() ? "christmas_chest" : "chest";

        if (CandyTweak.OLD_CHEST.get())
            substitute(resources, ITEMS + "chest", ITEMS + chest);

        if (CandyTweak.OLD_ENDER_CHEST.get())
            substitute(resources, ITEMS + "ender_chest", ITEMS + "ender_chest");

        if (CandyTweak.OLD_TRAPPED_CHEST.get())
            substitute(resources, ITEMS + "trapped_chest", ITEMS + "trapped_chest");
    }

    private static <T> void substitute(Map<Identifier, T> resources, String vanilla, String nostalgic)
    {
        Identifier target = Identifier.fromNamespaceAndPath(MINECRAFT, vanilla + JSON);
        Identifier source = Identifier.fromNamespaceAndPath(NostalgicTweaks.MOD_ID, nostalgic + JSON);
        T value = resources.get(source);

        if (value != null)
            resources.put(target, value);
    }
}
