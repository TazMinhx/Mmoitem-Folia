package net.Indyuce.mmoitems.stat.history;

import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonObject;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.mmoitem.MMOItem;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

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
        StatComponent component;
        if (ogStatsEncode != null) {

            // Decompress tags
            ArrayList<ItemTag> ogDecoded = ItemTag.decompressTags(ogStatsEncode.getAsJsonArray());


            sData = stat.getLoadedNBT(ogDecoded);

            // OG Not included (because its clear)
        } else {

            // Just generate as clear
            sData = stat.getClearStatData();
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
                            StatData gemData = stat.getLoadedNBT(tags);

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
                    StatData exData = stat.getLoadedNBT(tags);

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
                            StatData modData = stat.getLoadedNBT(tags);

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

}
