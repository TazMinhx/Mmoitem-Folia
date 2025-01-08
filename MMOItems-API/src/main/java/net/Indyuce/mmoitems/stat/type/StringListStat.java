package net.Indyuce.mmoitems.stat.type;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StringListStat extends ItemStat<ArrayComponent<StringComponent>> {
    public StringListStat(String id, Material mat, String name, String[] lore, String[] types, Material... materials) {
        super(id, mat, name, lore, types, materials);

        // TODO deprecated
    }

    public StringListStat(String id, String[] types) {
        super(id, types);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<StringComponent> component) {

        // Empty stuff
        if (component.getComponents().isEmpty()) return;

        if (displaysInLore()) {
            boolean notEmpty = false;
            StringBuilder joined = new StringBuilder();

            for (StringComponent subcomp : component.getComponents()) {
                joined.append(subcomp.getValue());
                if (notEmpty) joined.append(", ");
                else notEmpty = true;
            }

            final String format = getGeneralStatFormat();
            final String finalStr = format.replace("{value}", joined);

            builder.getLore().insert(getPath(), finalStr);
        }

        writeJsonToNbt(builder, component);
    }

    @Nullable
    @Override
    public ArrayComponent<StringComponent> read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }
}
