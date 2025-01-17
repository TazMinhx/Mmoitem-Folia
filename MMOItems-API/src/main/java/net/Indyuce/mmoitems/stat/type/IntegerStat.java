package net.Indyuce.mmoitems.stat.type;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.data.DoubleData;
import net.Indyuce.mmoitems.stat.data.type.StatData;
import net.Indyuce.mmoitems.stat.data.type.UpgradeInfo;
import net.Indyuce.mmoitems.stat.type.extra.Previewable;
import net.Indyuce.mmoitems.stat.type.extra.Upgradable;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class IntegerStat extends ItemStat<IntegerComponent> implements Previewable<NumericStatFormula, DoubleData>, Upgradable {
    public IntegerStat(String id, String[] types) {
        super(id, types);
    }

    public IntegerStat(String id, Material mat, String name, String lore, String[] types) {
        super(id, types);

        setComponentType(NumberComponentType.integer()
                .name(name)
                .icon(mat)
                .trimdesc(lore)
                .build());

        setMergeable(true);
    }

    @Nullable
    @Override
    public IntegerComponent read(ReadMMOItem mmoitem) {
        int intValue = mmoitem.getNBT().getInteger(getNBTPath());

        // TODO using NBTTags you cannot make a difference between no tag and == 0
        // perhaps it will be possible to do that using persistentDataContainers
        return intValue == 0 ? null : new IntegerComponent(intValue);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull IntegerComponent component) {
        if (component.getValue() == 0) return;

        // TODO same thing as doubles you know what i mean (non zero rules?)

        writeIntToNbt(builder, component);

        if (displaysInLore()) {
            String format = getGeneralStatFormat().replace("{value}", String.valueOf(component.getValue()));
            builder.getLore().insert(getPath(), format);
        }
    }

    protected void writeIntToNbt(ItemStackBuilder builder, IntegerComponent component) {
        builder.addItemTag(new ItemTag(getNBTPath(), component.getValue()));
    }

    @Override
    public void whenPreviewed(@NotNull ItemStackBuilder item, @NotNull DoubleData currentData, @NotNull NumericStatFormula templateData) throws IllegalArgumentException {
        previewPlaceholderTodo(item);
    }

    @NotNull
    @Override
    public UpgradeInfo loadUpgradeInfo(@Nullable Object obj) throws IllegalArgumentException {

        // Return result of thay
        return DoubleStat.DoubleUpgradeInfo.GetFrom(obj);
    }

    @NotNull
    @Override
    public StatData apply(@NotNull StatData original, @NotNull UpgradeInfo info, int level) {

        // Must be DoubleData
        int i = level;
        if (original instanceof DoubleData && info instanceof DoubleStat.DoubleUpgradeInfo) {

            // Get value
            double value = ((DoubleData) original).getValue();

            // If leveling up
            if (i > 0) {

                // While still positive
                while (i > 0) {

                    // Apply PMP Operation Positively
                    value = ((DoubleStat.DoubleUpgradeInfo) info).getPMP().apply(value);

                    // Decrease
                    i--;
                }

                // Degrading the item
            } else if (i < 0) {

                // While still negative
                while (i < 0) {

                    // Apply PMP Operation Reversibly
                    value = ((DoubleStat.DoubleUpgradeInfo) info).getPMP().reverse(value);

                    // Decrease
                    i++;
                }
            }

            // Update
            ((DoubleData) original).setValue(value);
        }

        // Upgraded
        return original;
    }
}
