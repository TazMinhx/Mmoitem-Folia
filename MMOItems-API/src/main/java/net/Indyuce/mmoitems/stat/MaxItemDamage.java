package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.data.DoubleData;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.bukkit.inventory.meta.Damageable;
import org.jetbrains.annotations.NotNull;

@VersionDependant(version = {1, 20, 5})
@HasCategory(cat = "durability")
public class MaxItemDamage extends IntegerStat implements GemStoneStat {
    public MaxItemDamage() {
        super("MAX_ITEM_DAMAGE", new String[]{"all"});

        setComponentType(NumberComponentType.integer()
                .icon(Material.DAMAGED_ANVIL)
                .name("Maximum Vanilla Durability")
                .trimdesc("(Only available in 1.20.5+) Maximum amount of durability on your item. This works using vanilla durability and is much more stable than Custom Durability.")
                .build());
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull IntegerComponent component) {
        Validate.isTrue(builder.getMeta() instanceof Damageable, "Item is not damageable");

        final int value = component.getValue();
        Validate.isTrue(value > 0, "Maximum durability must be positive");

        // Edit meta
        ((Damageable) builder.getMeta()).setMaxDamage(component.getValue());

        // Save in NBT
        writeIntToNbt(builder, component);
    }

    @Override
    public void whenPreviewed(@NotNull ItemStackBuilder item, @NotNull DoubleData currentData, @NotNull NumericStatFormula templateData) throws IllegalArgumentException {
        previewPlaceholderTodo(item);
    }
}
