package net.Indyuce.mmoitems.stat.history;

import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.item.NBTCompound;
import io.lumine.mythic.lib.api.item.NBTItem;
import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonObject;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.mmoitem.MMOItem;
import net.Indyuce.mmoitems.api.item.mmoitem.VolatileMMOItem;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class LegacyStatHistoryFormat {

    private static final String ENC_STAT = "Stat", ENC_OGS = "OGStory", ENC_GSS = "Gemstory", ENC_EXS = "Exstory", ENC_MOD = "Mod";

    @BackwardsCompatibility(version = "7.0")
    public static StatHistory<?> fromOldFormatJson(@NotNull MMOItem iSource, @NotNull JsonObject json) {

        // Get the stat we're searching for
        JsonElement statEncode;
        JsonElement ogStatsEncode = null;
        JsonElement gemsEncode = null;
        JsonElement extEncode = null;
        JsonElement modEncode = null;

        // It has stat information right?
        if (json.has(ENC_STAT)) {
            statEncode = json.get(ENC_STAT);
        } else {
            return null;
        }
        if (json.has(ENC_OGS)) {
            ogStatsEncode = json.get(ENC_OGS);
        }
        if (json.has(ENC_GSS)) {
            gemsEncode = json.get(ENC_GSS);
        }
        if (json.has(ENC_EXS)) {
            extEncode = json.get(ENC_EXS);
        }
        if (json.has(ENC_MOD)) {
            modEncode = json.get(ENC_MOD);
        }

        // It is a primitive right
        if (!statEncode.isJsonPrimitive()) {
            return null;
        }
        if (ogStatsEncode != null && !ogStatsEncode.isJsonArray()) {
            return null;
        }
        if (gemsEncode != null && !gemsEncode.isJsonArray()) {
            return null;
        }
        if (extEncode != null && !extEncode.isJsonArray()) {
            return null;
        }
        if (modEncode != null && !modEncode.isJsonArray()) {
            return null;
        }

        // Get string
        String statInternalName = statEncode.getAsJsonPrimitive().getAsString();

        // Get stat
        ItemStat stat = MMOItems.plugin.getStats().get(statInternalName);

        // Nope
        if (stat == null) {
            return null;
        }

        // To know the stat it was
        StatComponent sData;
        if (ogStatsEncode != null) {

            // Decompress tags
            ArrayList<ItemTag> ogDecoded = ItemTag.decompressTags(ogStatsEncode.getAsJsonArray());
            sData = proxy(stat, ogDecoded);

            // OG Not included (because its clear)
        } else {

            // Just generate as clear
            sData = stat.generateEmptyComponent();
        }

        // Validate non null
        if (sData == null) {
            return null;
        }


        // Can now generate stat history
        StatHistory sHistory = new StatHistory(iSource, stat, sData);

        //region Getting Gem Stone History
        if (gemsEncode != null) {

            // Decompress gems
            for (JsonElement elmnt : gemsEncode.getAsJsonArray()) {

                // Must be an object
                if (elmnt.isJsonObject()) {

                    // Get as Object
                    JsonObject element = elmnt.getAsJsonObject();

                    // Get map
                    Set<Map.Entry<String, JsonElement>> contained = element.entrySet();

                    // There should be exacly one but anyway;
                    for (Map.Entry<String, JsonElement> entry : contained) {

                        // Get path (Gemstone UUID)
                        String gemUUID = entry.getKey();

                        // Attempt to parse gemuuid
                        UUID actualUUID = MMOUtils.UUIDFromString(gemUUID);

                        // Get Stat compressed tag
                        JsonElement compressedTags = entry.getValue();

                        // Succeed?
                        if (compressedTags.isJsonArray() && actualUUID != null) {

                            // Continue...
                            ArrayList<ItemTag> tags = ItemTag.decompressTags(compressedTags.getAsJsonArray());

                            // Generate data
                            StatComponent gemData = proxy(stat, tags);

                            // Validated?
                            if (gemData != null) {

                                // Add
                                sHistory.registerGemstoneData(actualUUID, gemData);
                            }
                        }
                    }
                }
            }
        }
        //endregion

        //region External Stat History
        if (extEncode != null) {

            // Decompress gems
            for (JsonElement elmnt : extEncode.getAsJsonArray()) {

                // Must be an array (compressed tags)
                if (elmnt.isJsonArray()) {

                    // Continue...
                    ArrayList<ItemTag> tags = ItemTag.decompressTags(elmnt.getAsJsonArray());

                    // Generate data
                    StatComponent exData = proxy(stat, tags);

                    // Validated?
                    if (exData != null) {

                        // Add
                        sHistory.registerExternalData(exData);
                    }
                }
            }
        }
        //endregion

        //region Modifier History
        if (modEncode != null) {

            // Decompress gems
            for (JsonElement elmnt : modEncode.getAsJsonArray()) {

                // Must be an object
                if (elmnt.isJsonObject()) {

                    // Get as Object
                    JsonObject element = elmnt.getAsJsonObject();

                    // Get map
                    Set<Map.Entry<String, JsonElement>> contained = element.entrySet();

                    // There should be exacly one but anyway;
                    for (Map.Entry<String, JsonElement> entry : contained) {

                        // Get path (Gemstone UUID)
                        String modUUID = entry.getKey();

                        // Attempt to parse gemuuid
                        UUID actualUUID = MMOUtils.UUIDFromString(modUUID);

                        // Get Stat compressed tag
                        JsonElement compressedTags = entry.getValue();

                        // Succeed?
                        if (compressedTags.isJsonArray() && actualUUID != null) {

                            // Continue...
                            ArrayList<ItemTag> tags = ItemTag.decompressTags(compressedTags.getAsJsonArray());

                            // Generate data
                            StatComponent modData = proxy(stat, tags);

                            // Validated?
                            if (modData != null) {

                                // Add
                                sHistory.registerModifierBonus(actualUUID, modData);
                            }
                        }
                    }
                }
            }
        }
        //endregion

        return sHistory;
    }

    @Nullable
    private static StatComponent proxy(ItemStat<?> itemStat, ArrayList<ItemTag> tags) {
        ItemTag found = ItemTag.getTagAtPath(itemStat.getNBTPath(), tags);
        if (found == null) return null;

        return itemStat.read(new VolatileMMOItem(new FakeNBTItem(found)));
    }

    public static class FakeNBTItem extends NBTItem {
        private final String key;
        private final Object value;

        public FakeNBTItem(ItemTag itemTag) {
            super(null);

            this.key = itemTag.getPath();
            this.value = itemTag.getValue();
        }

        @Override
        public ItemStack getItem() {
            throw new RuntimeException("not supported");
        }

        @Override
        public Object get(String s) {
            return s.equals(key) ? value : null;
        }

        @Override
        public String getString(String s) {
            return s.equals(key) ? (String) value : null;
        }

        @Override
        public boolean hasTag(String s) {
            return s.equals(key);
        }

        @Override
        public boolean getBoolean(String s) {
            return s.equals(key) ? (Boolean) value : false;
        }

        @Override
        public double getDouble(String s) {
            return s.equals(key) ? (Double) value : 0;
        }

        @Override
        public int getInteger(String s) {
            return s.equals(key) ? (Integer) value : 0;
        }

        @Override
        public NBTItem setInteger(String s, int i) {
            throw new RuntimeException("not supported");
        }

        @Override
        public NBTItem setDouble(String s, double v) {
            throw new RuntimeException("not supported");
        }

        @Override
        public NBTItem setString(String s, @NotNull String s1) {
            throw new RuntimeException("not supported");
        }

        @Override
        public NBTItem setBoolean(String s, boolean b) {
            throw new RuntimeException("not supported");
        }

        @Override
        public NBTCompound getNBTCompound(String s) {
            throw new RuntimeException("not supported");
        }

        @Override
        public NBTItem addTag(List<ItemTag> list) {
            throw new RuntimeException("not supported");
        }

        @Override
        public NBTItem removeTag(String... strings) {
            throw new RuntimeException("not supported");
        }

        @Override
        public Set<String> getTags() {
            throw new RuntimeException("not supported");
        }

        @Override
        public ItemStack toItem() {
            throw new RuntimeException("not supported");
        }

        @Override
        public int getTypeId(String s) {
            throw new RuntimeException("not supported");
        }

        @Override
        public void setCanMine(Collection<Material> collection) {
            throw new RuntimeException("not supported");
        }
    }
}
