package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "item")
public class CustomModelData extends IntegerStat implements GemStoneStat {
    public CustomModelData() {
        super("CUSTOM_MODEL_DATA", new String[]{"!block", "all"});

        setComponentType(NumberComponentType.integer()
                .icon(Material.PAINTING)
                .name("Custom Model Data")
                .trimDescription("The 1.14+ custom model data of your item.")
                .build());

        setDisplayInLore(false);

        setItemMetaSaved(true);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull IntegerComponent component) {
        if (component.getValue() == 0) return;

        builder.getMeta().setCustomModelData(component.getValue());
        writeIntToNbt(builder, component);
    }
}
