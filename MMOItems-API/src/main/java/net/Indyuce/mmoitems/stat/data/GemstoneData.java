package net.Indyuce.mmoitems.stat.data;

import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonObject;
import net.Indyuce.mmoitems.api.item.mmoitem.LiveMMOItem;
import net.Indyuce.mmoitems.stat.GemUpgradeScaling;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Deprecated
@SuppressWarnings("unused")
public class GemstoneData {
    private final String name;
    @NotNull
    private final UUID historicUUID;
    @Nullable
    private final String mmoitemType;
    @Nullable
    private final String mmoitemID;

    @Nullable
    private String socketColor;
    @Nullable
    private Integer levelPut;

    public GemstoneData cloneGem() {

        GemstoneData ret = new GemstoneData(getName(), getMMOItemType(), getMMOItemID(), getSocketColor(), getHistoricUUID());
        ret.setLevel(getLevel());

        return ret;
    }

    /**
     * Gemstone equals method is for practical purposes and only checks that
     * this other thing is both a GemstoneData and has the same UUID.
     *
     * @param obj Object to compare with
     * @return <code>true</code> if they have the same {@link #getHistoricUUID()}
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof GemstoneData)) {
            return false;
        }

        return ((GemstoneData) obj).getHistoricUUID().equals(getHistoricUUID());
    }

    @Nullable
    public String getMMOItemType() {
        return mmoitemType;
    }

    @Nullable
    public String getMMOItemID() {
        return mmoitemID;
    }

    /**
     * If known, the socket colour this gem was put into
     */
    @Nullable
    public String getSocketColor() {
        return socketColor;
    }

    /**
     * This constructor is not really performance friendly. It should only be
     * used when applying gem stones to keep max performance.
     */
    public GemstoneData(@NotNull JsonObject object) {

        // GEt Name
        name = object.get("Name").getAsString();

        // Get Stats
        //object.getAsJsonObject("Stats").entrySet() .forEach(entry -> this.stats.put(MMOItems.plugin.getStats().get(entry.getKey()), entry.getValue().getAsDouble()));

        // Get Abilities
        //object.getAsJsonArray("Abilities").forEach(element -> this.abilities.add(new AbilityData(element.getAsJsonObject())));

        // Get Permanent Potion Effects
        //object.getAsJsonObject("Effects").entrySet().forEach(entry -> this.effects.add(new PotionEffectData(PotionEffectType.getByName(entry.getKey()), entry.getValue().getAsInt())));

        // Get assigned HUUID, Assign new if its an olden item without it :>
        JsonElement uuid = object.get("History");
        if (uuid != null) {

            // Its of this gen of gemstones...
            String hUUID = uuid.getAsString();
            UUID hisUUID = MMOUtils.UUIDFromString(hUUID);
            if (hisUUID != null) {
                historicUUID = hisUUID;
            } else {
                historicUUID = UUID.randomUUID();
            }

            // Get Type and IDs
            JsonElement gType = object.get("Type");
            JsonElement gID = object.get("Id");
            if (gType != null) {
                mmoitemType = gType.getAsString();
            } else {
                mmoitemType = null;
            }
            if (gID != null) {
                mmoitemID = gID.getAsString();
            } else {
                mmoitemID = null;
            }

            JsonElement level = object.get("Level");
            if (level != null && level.isJsonPrimitive()) {
                levelPut = level.getAsJsonPrimitive().getAsInt();
            } else {
                levelPut = null;
            }
            //LVL//MMOItems.log("\u00a73 -\u00a7b-\u00a73-\u00a77 Read Level: \u00a7b" + levelPut);

            JsonElement color = object.get("Color");
            if (color != null && color.isJsonPrimitive()) {
                socketColor = color.getAsJsonPrimitive().getAsString();
            } else {
                socketColor = null;
            }

        } else {
            historicUUID = UUID.randomUUID();
            mmoitemID = null;
            mmoitemType = null;
            socketColor = null;
        }
    }

    /**
     * Create a GemStoneData from a GemStone MMOItem.
     * <p></p>
     * Basically extracts all the useable stats from the MMOItem, to have them ready to apply onto another MMOItem.
     *
     * @param color Color of the slot this gem was inserted onto.
     */
    public GemstoneData(@NotNull LiveMMOItem gemStoneMMOItem, @Nullable String color) {
        this(gemStoneMMOItem, color, UUID.randomUUID());
    }

    /**
     * Create a GemStoneData from a GemStone MMOItem.
     * <p></p>
     * Basically extracts all the useable stats from the MMOItem, to have them ready to apply onto another MMOItem.
     *
     * @param color Color of the slot this gem was inserted onto.
     */
    public GemstoneData(@NotNull LiveMMOItem gemStoneMMOItem, @Nullable String color, @NotNull UUID forcedHistoryUUID) {

        // Get Name to Display
        name = MMOUtils.getDisplayName(gemStoneMMOItem.getNBT().getItem());

        // Generate own historic UUID
        historicUUID = forcedHistoryUUID;
        mmoitemID = gemStoneMMOItem.getId();
        mmoitemType = gemStoneMMOItem.getType().getId();
        socketColor = color;
    }

    /**
     * This is a completely empty builder.
     * <p></p>
     * You may add whatever you want with <code>addAbility()</code>,<code>addPermamentEffect</code>, or most widely usedly, <code>setStat()</code>.
     * <p></p>
     *
     * @param name Name to display in the lore of the item when you put the gemstone into it.
     * @deprecated This gem stone will not have a type/id and will cause problems when trying to remove it from items with a consumable.
     */
    public GemstoneData(@NotNull String name) {
        this.name = name;
        mmoitemID = null;
        mmoitemType = null;
        socketColor = null;
        historicUUID = UUID.randomUUID();
    }

    /**
     * This is at which level (of the item) the gemstone was placed onto the item.
     * <p>A null level means this gem does not scale.</p>
     * <p></p>
     * For scaling purposes of stat {@link GemUpgradeScaling}
     */
    public void setLevel(@Nullable Integer l) {
        //LVL//MMOItems.log("\u00a73 -\u00a7b-\u00a73-\u00a77 Set Level: \u00a7b" + l);
        levelPut = l;
    }

    /**
     * This is at which level (of the item) the gemstone was placed onto the item.
     * <p>A null level means this gem does not scale.</p>
     * <p></p>
     * For scaling purposes of stat {@link GemUpgradeScaling}
     */
    @Nullable
    public Integer getLevel() {
        return levelPut;
    }

    /**
     * Does this gem scale with item upgrades?
     */
    public boolean isScaling() {
        return levelPut != null;
    }

    /**
     * This is a completely empty builder.
     * <p></p>
     * You may add whatever you want with <code>addAbility()</code>,<code>addPermamentEffect</code>, or most widely usedly, <code>setStat()</code>.
     *
     * @param name  Name to display in the lore of the item when you put the gemstone into it.
     * @param color Color of the socket this gem is inserted onto
     */
    public GemstoneData(@NotNull String name, @Nullable String type, @Nullable String id, @Nullable String color) {
        this.name = name;
        mmoitemID = id;
        mmoitemType = type;
        socketColor = color;
        historicUUID = UUID.randomUUID();
    }

    /**
     * This is a completely empty builder.
     * <p></p>
     * You may add whatever you want with <code>addAbility()</code>,<code>addPermamentEffect</code>, or most widely usedly, <code>setStat()</code>.
     *
     * @param name  Name to display in the lore of the item when you put the gemstone into it.
     * @param color Color of the socket this gem is inserted onto
     */
    public GemstoneData(@NotNull String name, @Nullable String type, @Nullable String id, @Nullable String color, @NotNull UUID uiid) {
        this.name = name;
        mmoitemID = id;
        mmoitemType = type;
        socketColor = color;
        historicUUID = uiid;
    }

    /**
     * Get the display text for when this is put into lore.
     */
    @NotNull
    public String getName() {
        return name;
    }

    /**
     * If known, the socket colour this gem was put into
     */
    public void setColour(@Nullable String color) {
        socketColor = color;
    }

    /**
     * Want to know which stats were given to the item by this gemstone (after applying upgrade scaling and such)? Use this!
     */
    @NotNull
    public UUID getHistoricUUID() {
        return historicUUID;
    }

    /**
     * To store onto the NBT of the item.
     */
    @NotNull
    public JsonObject toJson() {
        JsonObject object = new JsonObject();
        object.addProperty("Name", name);
        object.addProperty("History", historicUUID.toString());
        if (mmoitemID != null) {
            object.addProperty("Id", mmoitemID);
        }
        if (mmoitemType != null) {
            object.addProperty("Type", mmoitemType);
        }
        if (levelPut != null) {
            //LVL//MMOItems.log("\u00a73 -\u00a7b-\u00a73-\u00a77 Saving Level: \u00a7b" + levelPut);
            object.addProperty("Level", levelPut);
        }
        object.addProperty("Color", socketColor);


        return object;
    }
}