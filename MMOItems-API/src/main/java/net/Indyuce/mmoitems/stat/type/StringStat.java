package net.Indyuce.mmoitems.stat.type;

import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.item.SupportedNBTTagValues;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.data.StringData;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

public class StringStat extends ItemStat<StringData, StringData> {

    @Deprecated
    public StringStat(String id, Material mat, String name, String[] lore, String[] types) {
        this(id, mat, name, MMOUtils.append(lore), types);
    }

    public StringStat(String id, Material mat, String name, String lore, String[] types) {
        super(id, types);

        setComponentType(StringComponentType.init()
                //.setKey(id)
                .setIcon(mat)
                .setName(name)
                .trimLore(lore)
                .build());
    }

    public StringStat(String id, String[] types) {
        super(id, types);
    }

    @Override
    public StringData whenInitialized(Object object) {
        return new StringData(object.toString());
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull StringData data) {

        // Add NBT
        item.addItemTag(getAppliedNBT(data));

        // Display in lore
        item.getLore().insert(getPath(), getGeneralStatFormat().replace("{value}", data.toString()));
    }

    @NotNull
    @Override
    public ArrayList<ItemTag> getAppliedNBT(@NotNull StringData data) {

        // Make Array
        ArrayList<ItemTag> ret = new ArrayList<>();

        // Add that tag
        ret.add(new ItemTag(getNBTPath(), data.toString()));

        // Thats it
        return ret;
    }

    @Override
    public void whenLoaded(@NotNull ReadMMOItem mmoitem) {

        // Get tags
        ArrayList<ItemTag> relevantTags = new ArrayList<>();

        // Add sole tag
        if (mmoitem.getNBT().hasTag(getNBTPath()))
            relevantTags.add(ItemTag.getTagAtPath(getNBTPath(), mmoitem.getNBT(), SupportedNBTTagValues.STRING));

        // Use that
        StringData bakedData = getLoadedNBT(relevantTags);

        // Valid?
        if (bakedData != null) {

            // Set
            mmoitem.setData(this, bakedData);
        }
    }

    @Nullable
    @Override
    public StringData getLoadedNBT(@NotNull ArrayList<ItemTag> storedTags) {

        // You got a double righ
        ItemTag tg = ItemTag.getTagAtPath(getNBTPath(), storedTags);

        // Found righ
        if (tg != null) {

            // Get number
            String value = (String) tg.getValue();

            // Thats it
            return new StringData(value);
        }

        // Fail
        return null;
    }

    @NotNull
    @Override
    public StringData getClearStatData() {
        return new StringData("");
    }
}
