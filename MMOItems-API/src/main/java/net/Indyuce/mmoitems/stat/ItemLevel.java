package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.item.SupportedNBTTagValues;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.data.DoubleData;
import net.Indyuce.mmoitems.stat.data.type.StatData;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

@HasCategory(cat = "rarity")
public class ItemLevel extends ItemStat<DoubleComponent> {
    public ItemLevel() {
        super("ITEM_LEVEL", null);

        setComponentType(NumberComponentType.integer().build());

        setInternal(true);
    }

    @Nullable
    @Override
    public StatComponent read(ReadMMOItem mmoitem) {
        return null;
    }

    @Nullable
    @Override
    public NumericStatFormula whenInitialized(Object object) {
        throw new RuntimeException("not supported");
    }

    @NotNull
    @Override
    public ArrayList<ItemTag> getAppliedNBT(@NotNull DoubleData data) {

        // Array
        ArrayList<ItemTag> ret = new ArrayList<>();

        // Add
        ret.add(new ItemTag(getNBTPath(), data.getValue()));

        return ret;
    }

    @Override
    public void whenLoaded(@NotNull ReadMMOItem mmoitem) {

        // Find relevant tags
        ArrayList<ItemTag> relevantTags = new ArrayList<>();
        if (mmoitem.getNBT().hasTag(getNBTPath()))
            relevantTags.add(ItemTag.getTagAtPath(getNBTPath(), mmoitem.getNBT(), SupportedNBTTagValues.DOUBLE));

        // Build StatData
        StatData data = getLoadedNBT(relevantTags);

        if (data != null) {
            mmoitem.setData(this, data);
        }
    }

    @Nullable
    @Override
    public DoubleData getLoadedNBT(@NotNull ArrayList<ItemTag> storedTags) {

        // Get tag
        ItemTag lTag = ItemTag.getTagAtPath(getNBTPath(), storedTags);

        // Found?
        if (lTag != null) {

            // Thats it
            return new DoubleData((double) lTag.getValue());
        }

        // Nope
        return null;
    }

    @NotNull
    @Override
    public DoubleData getClearStatData() {
        return new DoubleData(0D);
    }
}
