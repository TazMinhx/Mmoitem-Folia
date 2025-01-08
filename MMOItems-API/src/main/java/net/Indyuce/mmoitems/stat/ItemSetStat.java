package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.ItemSet;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "rarity")
public class ItemSetStat extends StringStat implements GemStoneStat {
    public ItemSetStat() {
        super("SET", new String[]{"!gem_stone", "!consumable", "!material", "!block", "!miscellaneous", "all"});

        setComponentType(StringComponentType.itemSet()
                .icon(Material.LEATHER_CHESTPLATE)
                .name("Item Set")
                .trimdesc("Item sets can give to the player extra bonuses that depend on how many items from the same set your wear.")
                .build());
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull StringComponent component) {
        if (component.getValue() == null || component.getValue().isEmpty()) return;

        // Display in lore
        ItemSet set = MMOItems.plugin.getSets().get(component.getValue());
        if (set == null) return;

        builder.getLore().insert("set", set.getLoreTag());
        writeStringToNbt(builder, component);
    }

    @Override
    @NotNull
    public String getNBTPath() {
        return "MMOITEMS_ITEM_SET";
    }
}
