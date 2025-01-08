package net.Indyuce.mmoitems.stat.block;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.DoubleComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.data.DoubleData;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "blocks")
public class BlockID extends DoubleStat {
    public BlockID() {
        super("BLOCK_ID", new String[]{"block"});

        setComponentType(NumberComponentType.integer()
                .icon(Material.STONE)
                .name("Block ID")
                .trimDescription("This value deterimnes what custom block will be placed on the ground.")
                .build());
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull DoubleComponent component) {
        if (component.getValue() == 0) return;

        builder.addItemTag();
        builder.getMeta().setCustomModelData((int) component.getValue() + 1000);
    }

    @Override
    public void whenPreviewed(@NotNull ItemStackBuilder item, @NotNull DoubleData currentData, @NotNull NumericStatFormula templateData) throws IllegalArgumentException {
        //TODO whenApplied(item, currentData);
    }
}
