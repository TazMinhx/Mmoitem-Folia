package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.BooleanComponent;
import net.Indyuce.mmoitems.stat.type.BooleanStat;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "durability")
public class Unbreakable extends BooleanStat {
    public Unbreakable() {
        super("UNBREAKABLE", Material.ANVIL, "Unbreakable",
                "Enables infinite durability.",
                null);

        // Unbreakable is already saved in the item meta
        // But apparently MMOItems is used to save it anyways lol
        //setSaveNbt(false);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull BooleanComponent component) {
        if (!component.getValue()) return;

        // Hide unbreakable, always
        builder.getMeta().setUnbreakable(true);
        builder.getMeta().addItemFlags(ItemFlag.HIDE_UNBREAKABLE);

        // Write to nbt
        writeBooleanToNbt(builder, component);
    }

    @Override
    @NotNull
    public String getNBTPath() {
        return "Unbreakable";
    }
}
