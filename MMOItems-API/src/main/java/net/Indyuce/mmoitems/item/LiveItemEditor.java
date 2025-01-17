package net.Indyuce.mmoitems.item;

import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.GemstoneComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.GemstonesComponent;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Used to modify an item which has already been generated.
 * <p>
 * There would be two ways to modify it:
 * <p>
 * Either selectively change one stat and only update it. In that case you don't need
 * to load all stats and components from the item, just load the item and only read
 * the NBT or meta properties that make sense.
 * <p>
 * Either fully load the item from scratch into the component map, edit it as much as
 * needed and regenerate the item afterward. Of course this takes more performance.
 *
 * @author Jules
 */
public class LiveItemEditor implements MMOItemInterface {
    private final Map<ItemStat<?>, StatComponent> components = new HashMap<>();

    private Set<UUID> gemstoneUuidCache;

    /**
     * This is used when clearing histories of components.
     *
     * @return A set of UUIDs of gemstones currently applied to the item.
     */
    @NotNull
    public Set<UUID> getGemstoneIdCache() {

        if (gemstoneUuidCache == null) {

            // Check gemstones
            GemstonesComponent gemstones = (GemstonesComponent) components.get(ItemStats.GEM_SOCKETS);
            if (gemstones == null) return gemstoneUuidCache = Set.of();

            gemstoneUuidCache = new HashSet<>();
            for (GemstoneComponent gemstone : gemstones.getGemstones())
                gemstoneUuidCache.add(gemstone.getUniqueId());
        }

        return gemstoneUuidCache;
    }

    public void flushGemstoneIdCache() {
        gemstoneUuidCache = null;
    }
}
