package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringListStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * The lore is not directly inserted into the final itemStack lore
 * because all stats have not registered all their lore placeholders
 * yet. The lore is only saved in a JSon array so that it can be
 * recalculated LATER on with right placeholders
 */
@HasCategory(cat = "tooltip")
public class Lore extends StringListStat {
    public Lore() {
        super("LORE", null);

        setComponentType(ArrayComponentType.arrayOf(StringComponentType.init()
                        .icon(Material.PAPER)
                        .name("Lore Line")
                        .build())
                .icon(Material.WRITABLE_BOOK)
                .name("Lore")
                .trimdesc("Give some tooltip lore to your item. You can't change the whole lore format from here.")
                .build());

        setGemstoneTransferable(false);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<StringComponent> component) {

        // Write to nbt
        writeJsonToNbt(builder, component);

        // Insert in lore
        List<String> toList = new ArrayList<>();
        for (StringComponent subcomp : component.asList())
            toList.add(subcomp.toString());
        builder.getLore().insert("lore", toList);
    }
}
