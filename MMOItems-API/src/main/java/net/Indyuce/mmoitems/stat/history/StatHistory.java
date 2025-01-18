package net.Indyuce.mmoitems.stat.history;

import io.lumine.mythic.lib.api.util.ui.FriendlyFeedbackCategory;
import io.lumine.mythic.lib.api.util.ui.FriendlyFeedbackProvider;
import io.lumine.mythic.lib.gson.JsonArray;
import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonObject;
import io.lumine.mythic.lib.gson.JsonParser;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.mmoitem.MMOItem;
import net.Indyuce.mmoitems.api.util.message.FFPMMOItems;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.GemstoneComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.GemstonesComponent;
import net.Indyuce.mmoitems.stat.data.type.Mergeable;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.apache.commons.lang.Validate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * The primordial problem is removing Gem Stones.
 * <p></p>
 * To achieve this, we must know which stat is from the item originally,
 * vs which stats were given to it from each gem stone. We must also
 * account for weapon upgrades and such.
 * <p></p>
 * This class will store the different sources of each stat UPON being modified.
 */
public class StatHistory<C extends StatComponent> {
    private final ItemStat<C> itemStat;
    private C originalData;
    private MMOItem parent;

    private HashMap<UUID, C> perModifierBonus = new HashMap<>();
    private ArrayList<C> perExternalData = new ArrayList<>();
    private HashMap<UUID, C> perGemstoneData = new HashMap<>();

    public StatHistory(@NotNull MMOItem parent, @NotNull ItemStat<C> itemStat, @NotNull C originalData) {
        this.parent = parent;
        this.itemStat = itemStat;
        this.originalData = originalData;
    }

    /**
     * Which stat is this the history of?
     */
    @NotNull
    public ItemStat<C> getItemStat() {
        return itemStat;
    }

    /**
     * What MMOItem is this StatHistory linked to?
     */
    @NotNull
    public MMOItem getMMOItem() {
        return parent;
    }

    /**
     * The first value ever recorded of this stat, in this item.
     * Presumably from when it was first generated.
     */
    @NotNull
    public C getOriginalData() {
        return originalData;
    }

    /**
     * @return Sure there is a Stat History and all but, does it
     *         actually have any information apart from the OG Data?
     */
    public boolean isEmpty() {

        // Important assumption for stats like Enchants and Display Name
        if (getItemStat().getHistoryPolicy() == HistoryPolicy.SAVE_BASE && !getOriginalData().isEmpty())
            return false;

        // Any gemstones or external SH? Then its NOT CLEAR
        if (!getAllGemstones().isEmpty() || !getExternalData().isEmpty() || !getAllModifiers().isEmpty()) {
            //CLR//MMOItems.log("\u00a7a -+- \u00a77Found Gemstones / ESH, \u00a7cnot clear. \u00a78{\u00a77" + getItemStat().getId() + "\u00a78}");
            return false;
        }

        // Is it clear?
        if (getOriginalData().isEmpty() && (!isUpgradeable() || getMMOItem().getUpgradeLevel() == 0)) {
            //CLR//MMOItems.log("\u00a7a -+- \u00a77Original data is clear & unupgraded, \u00a7aclear. \u00A73(\u00a78Upgradeable? \u00a7b" + isUpgradeable() + "\u00a78, Upgrade Level:\u00a7b " + getMMOItem().getUpgradeLevel() + "\u00a73) \u00a78{\u00a77" + getItemStat().getId() + "\u00a78}");
            return true;
        }

        // Exactly the same as the MMOItem? [This check should basically always be true though]
        //CLR//if (getOriginalData().equals(getMMOItem().getData(getItemStat()))) { MMOItems.log("\u00a7a -+- \u00a77Original data has never been merged, \u00a7aclear. \u00a78{\u00a77" + getItemStat().getId() + "\u00a78}"); }
        return getOriginalData().equals(getMMOItem().getData(getItemStat()));
    }

    @NotNull
    public StatHistory<C> setParent(@NotNull MMOItem parent) {
        this.parent = parent;
        return this;
    }

    /**
     * The first value ever recorded of this stat, in this item.
     * Presumably from when it was first generated.
     */
    public void setOriginalData(@NotNull C c) {
        Validate.notNull(c, "Original data cannot be null");
        originalData = c;
    }

    /**
     * @return The total bonus given by modifiers that
     *         were rolled when the item was first created.
     */
    @Nullable
    public C getModifiersBonus(@NotNull UUID of) {
        return perModifierBonus.get(of);
    }

    /**
     * @param of   UUID to link this modifier to
     * @param data The total bonus given by modifiers that
     *             were rolled when the item was first created.
     */
    public void registerModifierBonus(@NotNull UUID of, @NotNull C data) {
        Validate.notNull(of, "Modifier UUID cannot be null");
        Validate.notNull(data, "Stat data cannot be null");
        if (data.isEmpty()) return;

        perModifierBonus.put(of, data);
    }

    /**
     * Removes the modifier of such UUID from those registered.
     *
     * @param of UUID of the modifier to remove.
     */
    public void removeModifierBonus(@NotNull UUID of) {
        perModifierBonus.remove(of);
    }

    /**
     * All the Stat Datas provided by Modifiers
     */
    @NotNull
    public ArrayList<UUID> getAllModifiers() {
        return new ArrayList<>(perModifierBonus.keySet());
    }

    /**
     * Clears modifier data. No way to undo so be wary of using.
     */
    public void clearModifiersBonus() {
        perModifierBonus.clear();
    }

    /**
     * The final modifier being provided by each gemstone.
     * GemStones may have scaled with upgrades, that will be accounted for.
     */
    @Nullable
    public C getGemstoneData(@NotNull UUID of) {
        return perGemstoneData.get(of);
    }

    /**
     * Removes the gem of such UUID from those registered.
     *
     * @param of UUID of the gem to remove.
     */
    public void removeGemData(@NotNull UUID of) {
        perGemstoneData.remove(of);
    }

    /**
     * All the Stat Datas provided by GemStones
     */
    @NotNull
    public ArrayList<UUID> getAllGemstones() {
        return new ArrayList<>(perGemstoneData.keySet());
    }

    /**
     * The final modifier being provided by each gemstone.
     * GemStones may have scaled with upgrades, that will be accounted for.
     * <p></p>
     * Basically, supposing this stands for a double data like <i>Attack Damage</i>:
     * <p>originally <code>+5</code>, now at level 2, with <code>+0.25</code> per level</p>
     * The value of this stat data will be <b><code>+5.5</code></b>
     */
    public void registerGemstoneData(@NotNull UUID of, @NotNull C data) {
        Validate.notNull(of, "Gemstone ID cannot be null");
        Validate.notNull(data, "Stat data cannot be null");
        if (data.isEmpty()) return;

        perGemstoneData.put(of, data);
    }

    /**
     * Clears gemstone data. No way to undo so be wary of using.
     */
    public void clearGemstones() {
        perGemstoneData.clear();
    }

    /**
     * Modifiers of unknown origin.
     * Presumably put here by external plugins I guess.
     * <p></p>
     * This returns the actual list, so modifying it will modify the 'external data'
     * <p></p>
     * <i>External Data</i> is just a fancy name for '<i>GemStones with no UUID</i>'
     * <p>They act as gem stones, adding together to produce the total of the item, but cannot be removed natively, since there is no way to tell them from each other.</p>
     * Well, I guess whatever plugin is putting them here may remove them by editing the list directly with <code>StatHistory.getExternalData()</code>
     */
    @NotNull
    public ArrayList<C> getExternalData() {
        return perExternalData;
    }

    /**
     * Merges all external stat datas of unknown
     * origin into one stat data instance.
     */
    public void fuseExternalData() {

        // Create Clear
        C theEXSH = getItemStat().generateEmptyComponent();
        for (C ex : getExternalData()) ((Mergeable) theEXSH).mergeWith((Mergeable) ex);

        // Clear and Register
        getExternalData().clear();
        registerExternalData(theEXSH);
    }

    /**
     * Modifiers of unknown origin.
     * Presumably put here by external plugins I guess.
     * <p></p>
     * <i>External Data</i> is just a fancy name for '<i>GemStones with no UUID</i>'
     * <p>They act as gem stones, adding together to produce the total of the item, but cannot be removed, since there is no way to tell them from each other.</p>
     * Well, I guess whatever plugin is putting them here may remove them by editing the list directly with <code>StatHistory.getExternalData()</code>
     */
    public void registerExternalData(@NotNull C data) {
        Validate.notNull(data, "Stat data cannot be null");
        if (data.isEmpty()) return;

        perExternalData.add(data);
    }

    /**
     * Clears exsh data. No way to undo so be wary of using.
     */
    public void clearExternalData() {
        perExternalData.clear();
    }

    /**
     * Checks the item and makes sure that the UUIDs attributed to gemstones
     * link to existing gemstones. Removes them if no such gemstone exists.
     */
    public void purgeGemstones() {

        // No socket history can be found => clear all gems
        // TODO implement a gem stone UUID cache in the MMOItem class.
        GemstonesComponent data = getMMOItem().getComponent(ItemStats.GEM_SOCKETS);
        if (data == null) {
            perGemstoneData.clear();
            return;
        }

        // Pb: intersecting between List and HashTable
        HashMap<UUID, C> newPerGemstoneData = new HashMap<>();
        for (GemstoneComponent gemData : data.getGemstones()) {
            final C found = perGemstoneData.get(gemData.getUniqueId());
            if (found != null) newPerGemstoneData.put(gemData.getUniqueId(), found);
        }
        perGemstoneData = newPerGemstoneData;
    }

    /**
     * This recalculates final value of the stats of the item.
     * <p></p>
     * This will not apply the changes, it will just give you the final
     * <code>StatData</code> that shall be applied (used when upgrading).
     */
    @NotNull
    public C recalculate(int level) {
        return recalculate(true, level);
    }

    /**
     * This recalculates values accounting only for gemstones and external data.
     * In case someone was wondered the contribution of upgrading the item, just
     * subtract it from {@link #recalculate(int)}.
     */
    @NotNull
    public C recalculateUnupgraded() {
        return recalculate(true, null);
    }

    private int findLevel(int upgradeLevel, UUID gemstoneId) {
        for (GemstoneComponent gemstone : getMMOItem().getGemstones())
            if (gemstone.getUniqueId().equals(gemstoneId))
                return gemstone.isScaling() ? gemstone.getLevel() : upgradeLevel;
        throw new IllegalArgumentException("Could not find level of gem " + gemstoneId);
    }

    /**
     * This recalculates final value of the stats of the item.
     * <p></p>
     * That is, it (in this order):
     * <p>1: Starts out with a fresh (empty) data
     * </p>2: Sums the original values
     * <p>3: Scales to current Upgrade Level
     * </p>4: Sums Gem Stone Data (which should be scaled accordingly [Upgrades are entirely merged into their data])
     * <p>5: Sums external data (modifiers that are not linked to an ID, I suppose by external plugins).
     */
    @NotNull
    public C recalculate(boolean purgeFirst, @Nullable Integer upgradeLevel) {
        if (purgeFirst) purgeGemstones();

        /*
        //TODO Upgrade
        final UpgradeInfo upgradeInfo = upgradeLevel != null &&
                upgradeLevel != 0 &&
                getItemStat() instanceof Upgradable ?
                getMMOItem().getUpgradeTemplate().getUpgradeInfo(getItemStat()) : null;
         */

        // Clone original
        C finalData = (C) originalData.clone();

        // Add modifiers (affected by upgrades as if they were base item data)
        for (C data : perModifierBonus.values()) itemStat.getComponentType().mergeComponents(finalData, data);

        //TODO Upgrade
        /*
        // Level up
        if (upgradeInfo != null)
            finalData = (Mergeable) ((Upgradable) getItemStat()).apply(finalData, upgradeInfo, upgradeLevel);
        */

        // Add up gemstones
        for (UUID gemstoneId : perGemstoneData.keySet()) {
            C gsData = getGemstoneData(gemstoneId);
            /*
            TODO Upgrade
            if (upgradeInfo != null) {
                int levelDifference = upgradeLevel - findLevel(upgradeLevel, gemstoneId);
                gsData = (Mergeable) ((Upgradable) getItemStat()).apply(gsData.clone(), upgradeInfo, levelDifference);
            }
            */
            itemStat.getComponentType().mergeComponents(finalData, gsData);
        }

        // Add up externals (who don't suffer upgrades)
        for (C externalData : getExternalData()) itemStat.getComponentType().mergeComponents(finalData, externalData);

        return finalData;
    }

    /**
     * To store onto the NBT of the item.
     */
    @NotNull
    public JsonObject toJson() {
        JsonObject object = new JsonObject();

        // To know the stat it was
        object.addProperty(ENC_STAT, getItemStat().getId());

        /*
         * Save the original data. It is redundant to save if it is clear though.
         *
         * Except for some class of stats, like Enchants or Item Name, which can be modified
         * through vanilla means. Keeping track of the base item data allows to distinguish
         * vanilla modifications and other modifications.
         */
        if (!getOriginalData().isEmpty() || getItemStat().getHistoryPolicy() == HistoryPolicy.SAVE_BASE)
            object.add(ENC_OGS, getItemStat().getComponentType().toJson(getOriginalData()));

        // Data from gems
        if (!perGemstoneData.isEmpty()) {
            JsonObject dataFromGems = new JsonObject();
            for (Map.Entry<UUID, C> entry : this.perGemstoneData.entrySet()) {
                if (entry.getValue().isEmpty()) continue;

                JsonElement jsonGemstoneData = getItemStat().getComponentType().toJson(entry.getValue());
                dataFromGems.add(entry.getKey().toString(), jsonGemstoneData);
            }
            object.add(ENC_GSS, dataFromGems);
        }

        // External data
        if (!perExternalData.isEmpty()) {
            JsonArray externalDatas = new JsonArray();
            for (C ex : perExternalData) {
                if (ex.isEmpty()) continue;

                JsonElement jsonExternalData = getItemStat().getComponentType().toJson(ex);
                externalDatas.add(jsonExternalData);
            }
            object.add(ENC_EXS, externalDatas);
        }

        // Modifier data
        if (!perModifierBonus.isEmpty()) {
            JsonObject modifierDatas = new JsonObject();
            for (Map.Entry<UUID, C> entry : perModifierBonus.entrySet()) {
                JsonElement jsonModifierData = getItemStat().getComponentType().toJson(entry.getValue());
                modifierDatas.add(entry.getKey().toString(), jsonModifierData);
            }
            object.add(ENC_MOD, modifierDatas);
        }

        return object;
    }

    /**
     * To store onto the NBT of the item.
     * <p></p>
     * I've heard its not very optimized, but honestly that just means that
     * instead of running in 0.0001s it runs in 0.0002s idk.
     * <p></p>
     * Still don't abuse calls to this. Try to do so only when necessary
     */
    @NotNull
    public String toNBTString() {
        return toJson().toString();
    }

    public boolean isUpgradeable() {
        return getMMOItem().hasUpgradeTemplate() && getMMOItem().getUpgradeTemplate().getUpgradeInfo(getItemStat()) != null;
    }

    /**
     * To read from NBT data. This undoes {@link #toJson()} basically.
     * <p></p>
     *
     * @param iSource The MMOItem you are trying to read the NBT of
     */
    @Nullable
    public static StatHistory<?> fromJson(@NotNull MMOItem iSource, @NotNull JsonObject json) {

        // [BACKWARDS COMPATIBILITY CODE] Check for old version
        JsonElement ogDataJson = json.get(ENC_OGS);
        if (ogDataJson != null && ogDataJson.isJsonArray())
            // Just call old shitty code. Will be done once
            // and then new format will generate a proper JSON object
            return LegacyStatHistoryFormat.fromOldFormatJson(iSource, json);

        // Find stat first
        String statId = json.get(ENC_STAT).getAsString();
        ItemStat<?> itemStat = MMOItems.plugin.getStats().get(statId);
        Validate.notNull(itemStat, String.format("Could not find stat of stat history from ID %s", statId));

        // Decode base stat
        StatComponent ogData = ogDataJson == null ? itemStat.generateEmptyComponent() : itemStat.getComponentType().fromJson(ogDataJson);
        StatHistory sHistory = new StatHistory(iSource, itemStat, ogData); // Initialize stat history

        // Decode data from gems
        JsonObject gemDataJson = json.getAsJsonObject(ENC_GSS);
        if (gemDataJson != null) for (String key : gemDataJson.keySet()) {
            UUID uuid = UUID.fromString(key);
            JsonElement componentJson = gemDataJson.get(key);
            sHistory.registerGemstoneData(uuid, itemStat.getComponentType().fromJson(componentJson));
        }

        // Decode external data
        JsonArray externalDataJson = json.getAsJsonArray(ENC_EXS);
        if (externalDataJson != null) for (JsonElement componentJson : externalDataJson)
            sHistory.registerExternalData(itemStat.getComponentType().fromJson(componentJson));

        // Decode modifier data
        JsonObject modifierDataJson = json.getAsJsonObject(ENC_MOD);
        if (modifierDataJson != null) for (String key : modifierDataJson.keySet()) {
            UUID uuid = UUID.fromString(key);
            JsonElement componentJson = modifierDataJson.get(key);
            sHistory.registerModifierBonus(uuid, itemStat.getComponentType().fromJson(componentJson));
        }

        return sHistory;
    }

    /**
     * To read from NBT data. This reverses {@link #toNBTString()} basically.
     * <p></p>
     * Will be null if some error happens
     */
    @Nullable
    public static StatHistory<?> fromNBTString(@NotNull MMOItem iSource, @NotNull String codedJson) {
        try {
            return fromJson(iSource, JsonParser.parseString(codedJson).getAsJsonObject());
        } catch (Throwable e) {
            FriendlyFeedbackProvider ffp = new FriendlyFeedbackProvider(FFPMMOItems.get());
            ffp.activatePrefix(true, "Stat History");
            ffp.log(FriendlyFeedbackCategory.ERROR, "Could not get stat history: $f{0}$b at $f{1}", e.getMessage(), e.getStackTrace()[0].toString());
            ffp.sendTo(FriendlyFeedbackCategory.ERROR, MMOItems.getConsole());
            return null;
        }
    }

    @SuppressWarnings("MethodDoesntCallSuperMethod")
    @NotNull
    public StatHistory<C> clone() {
        StatHistory<C> res = new StatHistory<>(getMMOItem(), itemStat, (C) getOriginalData().clone());

        perGemstoneData.forEach((uuid, statData) -> res.perGemstoneData.put(uuid, (C) statData.clone()));
        perExternalData.forEach(statData -> res.perExternalData.add((C) statData.clone()));
        perModifierBonus.forEach((uuid, statData) -> res.perModifierBonus.put(uuid, (C) statData.clone()));

        return res;
    }

    private static final String ENC_STAT = "Stat",
            ENC_OGS = "OGStory",
            ENC_GSS = "Gemstory",
            ENC_EXS = "Exstory",
            ENC_MOD = "Mod";

    //region Deprecated

    @Deprecated
    public void assimilate(@NotNull StatHistory<?> other) {
        if (other.getItemStat().getNBTPath().equals(getItemStat().getNBTPath())) {
            for (UUID exUID : other.getAllGemstones()) registerGemstoneData(exUID, (C) other.getGemstoneData(exUID));
            for (StatComponent ex : other.getExternalData()) registerExternalData((C) ex);
            for (UUID exUID : other.getAllModifiers()) registerModifierBonus(exUID, (C) other.getModifiersBonus(exUID));
        }
    }

    /**
     * @see #setParent(MMOItem)
     * @see #clone()
     * @deprecated
     */
    @Deprecated
    public StatHistory clone(@NotNull MMOItem newParent) {
        final StatHistory his = clone();
        his.setParent(newParent);
        return his;
    }

    /**
     * @see MMOItem#computeStatHistory(ItemStat)
     * @deprecated
     */
    @NotNull
    @Deprecated
    public static StatHistory from(@NotNull MMOItem ofItem, @NotNull ItemStat ofStat) {
        return ofItem.computeStatHistory(ofStat);
    }

    @NotNull
    @Deprecated
    public static StatHistory from(@NotNull MMOItem parentItem, @NotNull ItemStat stat, boolean forceNew) {

        if (forceNew) {
            StatHistory newHist = new StatHistory(parentItem, stat, Objects.requireNonNull(parentItem.getComponent(stat)));
            parentItem.setStatHistory(stat, newHist);
            return newHist;
        }

        return parentItem.computeStatHistory((ItemStat<?>) stat);
    }

    @NotNull
    @Deprecated
    public C recalculateUnupgraded(boolean withPurge) {
        return recalculate(withPurge, null);
    }

    /**
     * @see #isEmpty()
     */
    @Deprecated
    public boolean isClear() {
        return isEmpty();
    }

    /**
     * @see #fuseExternalData()
     */
    @Deprecated
    public void consolidateEXSH() {
        fuseExternalData();
    }

    //endregion
}
