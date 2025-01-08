package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "vanilla_attribute")
@VersionDependant(version = {1, 20, 5})
public class MaxStackSize extends IntegerStat implements GemStoneStat {
    public MaxStackSize() {
        super("MAX_STACK_SIZE", Material.CHEST, "Max Stack Size", "Maximum amount of items which can be stacked together (1.20.5+). Maximum value is 99.", new String[]{"all"});

        setItemMetaSaved(true);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull IntegerComponent component) {
        if (component.getValue() == 0) return;

        builder.getMeta().setMaxStackSize(Math.max(1, Math.min(99, component.getValue())));
        writeIntToNbt(builder, component);
    }
}
