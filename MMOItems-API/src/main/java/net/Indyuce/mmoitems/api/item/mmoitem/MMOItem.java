package net.Indyuce.mmoitems.api.item.mmoitem;

import io.lumine.mythic.lib.api.item.NBTItem;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.ItemTier;
import net.Indyuce.mmoitems.api.Type;
import net.Indyuce.mmoitems.api.UpgradeTemplate;
import net.Indyuce.mmoitems.api.item.ItemReference;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.util.MMOItemReforger;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.GemstoneComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.GemstonesComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.UpgradeComponent;
import net.Indyuce.mmoitems.stat.data.DoubleData;
import net.Indyuce.mmoitems.stat.data.type.Mergeable;
import net.Indyuce.mmoitems.stat.data.type.StatData;
import net.Indyuce.mmoitems.stat.history.StatHistory;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.tooltip.TooltipTexture;
import net.Indyuce.mmoitems.util.Pair;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@SuppressWarnings("unused")
public class MMOItem implements ItemReference {
    private final Type type;
    private final String id;

    /**
     * Where data about all the item stats is stored. When the item is
     * generated, this map is read and all the stats are applied. The order in
     * which stats are added is not very important anymore
     */
    @NotNull
    private final Map<ItemStat<?>, StatComponent> components = new HashMap<>();

    /**
     * Constructor used to generate an ItemStack based on some stat data
     *
     * @param type The type of the item you want to create
     * @param id   The id of the item, make sure it is different from other
     *             existing items not to interfere with MI features like the
     *             dynamic item updater
     */
    public MMOItem(Type type, String id) {
        this.type = type;
        this.id = id;
    }

    @Override
    public Type getType() {
        return type;
    }

    @Override
    public String getId() {
        return id;
    }

    /**
     * @return Collection of all item stats which have some data on this mmoitem
     */
    @NotNull
    public Set<ItemStat<?>> getStats() {
        return components.keySet();
    }

    @Nullable
    public <C extends StatComponent> C getComponent(@NotNull ItemStat<C> stat) {
        StatComponent found = components.get(stat);
        return found == null ? null : (C) found;
    }

    public boolean hasComponent(@NotNull ItemStat<?> stat) {
        return components.containsKey(stat);
    }

    @Nullable
    public <C extends StatComponent> C setComponent(@NotNull ItemStat<C> stat, @Nullable C component) {
        return (C) components.put(stat, component);
    }

    @Nullable
    public <C extends StatComponent> C computeComponent(@NotNull ItemStat<C> stat) {
        return (C) components.computeIfAbsent(stat, ItemStat::generateEmptyComponent);
    }

    public <C extends StatComponent> void mergeComponentInto(@NotNull ItemStat<C> stat, @NotNull C component, @Nullable UUID associatedGemStone) {


    }

    //region Deprecated

    /**
     * Will merge that data into this item:
     * <p></p>
     * If the item does not have this stat yet, it will be set with <code>MMOItem.setData()</code>
     * <p>If this data is not <code>Mergeable</code>, it will also be set</p>
     * <p></p>
     * Otherwise, the data will be merged with the previous. If an UUID is provided, it will also be
     * stored as a GemStone in the history, allowing to be removed from the item with that same UUID.
     */
    @Deprecated
    public void mergeData(@NotNull ItemStat stat, @NotNull StatData data, @Nullable UUID associatedGemStone) {

        /*
        TODO
        // Merge if possible, otherwise write over
        if (data instanceof Mergeable) {

            // Prepare to merge, gather history
            StatHistory sHistory = computeStatHistory(stat);
            if (associatedGemStone != null) sHistory.registerGemstoneData(associatedGemStone, data);
            else sHistory.registerExternalData(data);
            setData(stat, sHistory.recalculate(getUpgradeLevel()));
        } else setData(stat, data);
         */
    }

    @Deprecated
    public void setData(@NotNull ItemStat stat, @NotNull StatData data) {
        //TODO remove usage
    }

    @Deprecated
    public void replaceData(@NotNull ItemStat stat, @NotNull StatData data) {
        //TODO remove usage
    }

    @Deprecated
    public void removeData(@NotNull ItemStat stat) {
        //TODO remove usage
    }

    @Deprecated
    public StatData getData(@NotNull ItemStat stat) {
        //TODO remove usage
        return null;
    }

    @Deprecated
    public boolean hasData(@NotNull ItemStat stat) {
        return false;
    }

    //endregion


    //region Building

    /**
     * @return A class which lets you build this mmoitem into an ItemStack
     */
    @NotNull
    public ItemStackBuilder newBuilder() {
        return new ItemStackBuilder(this);
    }

    /***
     * @return A cloned instance of this mmoitem. This does NOT clone the
     *         StatData instances! If you edit these statDatas, the previous
     *         mmoitem will be edited as well.
     */
    @SuppressWarnings("MethodDoesntCallSuperMethod")
    @Override
    public MMOItem clone() {
        final MMOItem clone = new MMOItem(type, id);

        // Clone stats
        clone.components.putAll(this.components);

        // Clone stat histories
        mergeableStatHistory.forEach((stat, hist) -> clone.mergeableStatHistory.put(stat, hist.clone().setParent(clone)));

        return clone;
    }
    //endregion

    //region Stat History Stuff
    /**
     * When merging stats (like applying a gemstone), the item must remember which were
     * its original stats, and from which gem stone came each stat, in order to allow
     * removal of gem stones in the future. This is where that is remembered.
     */
    @NotNull
    private final Map<ItemStat<?>, StatHistory<?>> mergeableStatHistory = new HashMap<>();

    public boolean hasStatHistory(@NotNull ItemStat<?> stat) {
        return stat instanceof Mergeable && mergeableStatHistory.containsKey(stat);
    }

    @Nullable
    public <C extends StatComponent> StatHistory<C> getStatHistory(@NotNull ItemStat<C> stat) {

        // TODO refactor
        if (stat.equals(ItemStats.ENCHANTS)) return computeStatHistory(stat);

        return (StatHistory<C>) mergeableStatHistory.get(stat);
    }

    /**
     * Gets the history associated to this stat, if there is any.
     * A stat history is basically the memory of its original stats,
     * from when it was created, its gemstone stats, those added by
     * which gem, and its bonuses due to upgrades.
     */
    @NotNull
    public <C extends StatComponent> StatHistory<C> computeStatHistory(@NotNull ItemStat<C> stat) {
        return (StatHistory<C>) mergeableStatHistory.computeIfAbsent(stat, ignore -> {
            final C currentData = computeComponent(stat);
            //Validate.isTrue(currentData instanceof Mergeable, "Stat " + itemStat.getId() + " is not mergeable");
            return new StatHistory<>(this, stat, currentData);
        });
    }

    @NotNull
    public ArrayList<StatHistory> getStatHistories() {
        return new ArrayList<>(mergeableStatHistory.values());
    }

    /**
     * Sets the history associated to this stat.
     * <p></p>
     * A stat history is basically the memory of its original stats,
     * from when it was created, its gemstone stats, those
     * added by which gem, and its upgrade bonuses.
     */
    public void setStatHistory(@NotNull ItemStat stat, @NotNull StatHistory hist) {
        mergeableStatHistory.put(stat, hist);
    }

    //region Other API

    /**
     * @return The tier of this item, if it has any
     */
    @Nullable
    public ItemTier getTier() {
        final StringComponent found = getComponent(ItemStats.TIER);
        return found != null ? MMOItems.plugin.getTiers().get(found.toString()) : null;
    }

    /**
     * @return Tooltip texture of this item, if it has any
     */
    @Nullable
    public TooltipTexture getTooltip() {
        final StringComponent found = getComponent(ItemStats.TOOLTIP);
        return found != null ? MMOItems.plugin.getLore().getTooltip(found.toString()) : null;
    }

    /**
     * A MMOItem from the template only has damage
     * from the ITEM_DAMAGE stat
     *
     * @return The damage suffered by this item
     */
    @Deprecated
    public int getDamage() {

        // Does it use MMO Durability?
        int maxDurability = hasComponent(ItemStats.MAX_DURABILITY) ? getComponent(ItemStats.MAX_DURABILITY).getValue() : -1;

        if (maxDurability > 0) {

            // Apparently we must do this
            NBTItem nbtItem = newBuilder().buildNBT();

            // Durability
            int durability = hasComponent(ItemStats.CUSTOM_DURABILITY) ? getComponent(ItemStats.CUSTOM_DURABILITY).getValue() : maxDurability;

            // Damage is the difference between max and current durability
            return maxDurability - durability;

        } else {

            // Use vanilla durability
            return hasComponent(ItemStats.ITEM_DAMAGE) ? getComponent(ItemStats.ITEM_DAMAGE).getValue() : 0;
        }
    }

    /**
     * A MMOItem from the template only has damage
     * from the ITEM_DAMAGE stat
     *
     * @param damage The damage suffered by this item
     */
    @Deprecated
    public void setDamage(int damage) {

        // Too powerful
        if (hasComponent(ItemStats.UNBREAKABLE)) return;

        // Does it use MMO Durability?
        int maxDurability = hasComponent(ItemStats.MAX_DURABILITY) ? getComponent(ItemStats.MAX_DURABILITY).getValue() : -1;

        if (maxDurability > 0) {

            // Apparently we must do this
            NBTItem nbtItem = newBuilder().buildNBT();

            // Durability
            setData(ItemStats.CUSTOM_DURABILITY, new DoubleData(maxDurability - damage));

            // Scale damage
            Material mat = hasComponent(ItemStats.MATERIAL) ? Objects.requireNonNull(getComponent(ItemStats.MATERIAL).getMaterial(), "Internal error") : Material.GOLD_INGOT;
            double multiplier = ((double) damage) * ((double) mat.getMaxDurability()) / ((double) maxDurability);
            if (multiplier == 0) return;

            // Set to some decent amount of damage
            setData(ItemStats.ITEM_DAMAGE, new DoubleData(multiplier));

        } else {

            // Use vanilla durability
            setData(ItemStats.ITEM_DAMAGE, new DoubleData(damage));
        }
    }
    //endregion

    //region Upgrading API

    /**
     * Upgrades this MMOItem one level.
     * <p></p>
     * <b>Make sure to check {@link #hasUpgradeTemplate()} before calling.</b>
     */
    public void upgrade() {

        // Upgrade through the template's API
        getUpgradeTemplate().upgrade(this);
    }

    /**
     * Whether this item has all the information
     * required to call [...]
     */
    public boolean hasUpgradeTemplate() {
        UpgradeComponent component = getComponent(ItemStats.UPGRADE);
        return component != null && component.getTemplate() != null;
    }

    /**
     * @return The upgrade level, or 0 if there is none.
     */
    public int getUpgradeLevel() {
        UpgradeComponent component = getComponent(ItemStats.UPGRADE);
        return component == null ? 0 : component.getLevel();
    }

    /**
     * @return The upgrade max level, or 0 if there is none.
     */
    public int getMaxUpgradeLevel() {
        UpgradeComponent component = getComponent(ItemStats.UPGRADE);
        return component == null ? 0 : component.getMax();
    }

    /**
     * <b>Make sure to check {@link #hasUpgradeTemplate()} before calling.</b>
     * <p></p>
     * This will fail and throw an exception if the MMOItem has no upgrade template.
     *
     * @return The upgrade template by which the MMOItem would upgrade normally.
     */
    @SuppressWarnings("ConstantConditions")
    @NotNull
    public UpgradeTemplate getUpgradeTemplate() {
        Validate.isTrue(hasUpgradeTemplate(), "Item has no upgrade information");

        // All Right
        UpgradeComponent data = getComponent(ItemStats.UPGRADE);

        // That's the template
        return data.getTemplate();
    }

    @NotNull
    public List<GemstoneComponent> getGemstones() {
        final GemstonesComponent data = getComponent(ItemStats.GEM_SOCKETS);
        return data == null ? new ArrayList<>() : data.getGemstones();
    }

    /**
     * @see #getGemstones()
     */
    @Deprecated
    public Set<GemstoneComponent> getGemStones() {
        return new HashSet<>(getGemstones());
    }
    //endregion

    //region Gem Sockets API

    /**
     * It is not 100% fool-proof, since some GemStones just don't have
     * enough information to be extracted (legacy gemstones).
     * <p></p>
     * Note that this is somewhat an expensive operation, restrain
     * from calling it much because it completely loads all the stats
     * of every Gem Stone.
     *
     * @return The list of GemStones contained here.
     */
    @NotNull
    public List<Pair<GemstoneComponent, MMOItem>> extractGemstones() {

        // Found?
        final @Nullable GemstonesComponent thisSocketsData = getComponent(ItemStats.GEM_SOCKETS);
        if (thisSocketsData == null) return new ArrayList<>();

        // Find restored items
        final List<Pair<GemstoneComponent, MMOItem>> pairs = new ArrayList<>();
        for (GemstoneComponent gem : thisSocketsData.getGemstones()) {
            final MMOItem restored = MMOItems.plugin.getMMOItem(MMOItems.plugin.getTypes().get(gem.getItemType()), gem.getItemId());
            if (restored != null) pairs.add(Pair.of(gem, restored));
        }

        // If RevID updating, no need to identify stats
        if (MMOItemReforger.gemstonesRevIDWhenUnsocket) return pairs;

        // Identify actual stats
        for (StatHistory hist : mergeableStatHistory.values())
            for (Pair<GemstoneComponent, MMOItem> gem : pairs) {
                final StatComponent historicGemData = hist.getGemstoneData(gem.getKey().getUniqueId());
                if (historicGemData != null) gem.getValue().setComponent(hist.getItemStat(), historicGemData);
            }

        return pairs;
    }

    /**
     * Extracts a single gemstone. Note that this only builds the original Gemstone MMOItem, and if you
     * wish to actually remove the GemStone, you must do so through {@link #removeGemstone(UUID, String)}
     *
     * @param gem Gemstone that you believe is in here
     * @return The gemstone as it was when inserted, or <code>null</code>
     *         if such gemstone is not in here.
     * @see #extractGemstones() More optimized method for extracting all gemstones at the same time.
     */
    @Nullable
    public MMOItem extractGemstone(@NotNull GemstoneComponent gem) {

        final MMOItem restored = MMOItems.plugin.getMMOItem(MMOItems.plugin.getTypes().get(gem.getItemType()), gem.getItemId());
        if (restored == null) return null;

        // If RevID updating, no need to identify stats
        if (MMOItemReforger.gemstonesRevIDWhenUnsocket) return restored;

        // Identify actual stats
        for (StatHistory hist : mergeableStatHistory.values()) {
            final StatComponent historicGemData = hist.getGemstoneData(gem.getUniqueId());
            if (historicGemData != null) restored.setComponent(hist.getItemStat(), historicGemData);
        }

        return restored;
    }

    /**
     * Deletes this UUID from all stat histories.
     *
     * @param gemUUID UUID of gem to remove
     * @param color   Color of the gem socket to restore. {@code null} to not restore socket.
     */
    public void removeGemstone(@NotNull UUID gemUUID, @Nullable String color) {

        // Get gemstone data
        if (!hasData(ItemStats.GEM_SOCKETS)) return;

        //GEM//MMOItems.log("\u00a7b-\u00a78-\u00a79-\u00a77 Extracting \u00a7e" + gemUUID.toString());
        StatHistory<GemstonesComponent> gemStory = computeStatHistory(ItemStats.GEM_SOCKETS);

        /*
         * We must only find the StatData where this gem resides,
         * and eventually the StatHistories of the affected stats
         * will purge themselves from extraneous gems (that are
         * no longer registered onto the GEM_SOCKETS history).
         */
        if (gemStory.getOriginalData().removeGem(gemUUID, color)) return;

        // Attempt gems
        for (UUID gemDataUUID : gemStory.getAllGemstones())
            if (gemStory.getGemstoneData(gemDataUUID).removeGem(gemUUID, color)) return;

        // Attempt externals
        for (GemstonesComponent externalData : gemStory.getExternalData())
            if (externalData.removeGem(gemUUID, color)) return;

        // Attempt gems
        for (UUID gemDataUUID : gemStory.getAllModifiers())
            if (gemStory.getModifiersBonus(gemDataUUID).removeGem(gemUUID, color)) return;
    }
    //endregion
}
