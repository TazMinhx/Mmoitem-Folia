package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.composite.ColorComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "item")
public class DyeColor extends ItemStat<ColorComponent> {
    public DyeColor() {
        super("DYE_COLOR", null);

        setComponentType(ObjectComponentType.color()
                .icon(Material.RED_DYE)
                .name("Dye Color")
                .trimdesc("Sets the dye color of leather player armor and leather horse armor, in RGB (red, green, blue) format.")
                .build());

        setCompatibleMaterials(Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS, Material.LEATHER_HORSE_ARMOR);

        // Saved in leather armor meta
        setItemMetaSaved(true);
    }

    @Nullable
    @Override
    public ColorComponent read(ReadMMOItem mmoitem) {
        ItemMeta iMeta = mmoitem.getNBT().getItem().getItemMeta();
        if (iMeta instanceof LeatherArmorMeta && ((LeatherArmorMeta) iMeta).isDyed())
            return new ColorComponent(((LeatherArmorMeta) iMeta).getColor());
        return null;

    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ColorComponent component) {
        if (builder.getMeta() instanceof LeatherArmorMeta)
            ((LeatherArmorMeta) builder.getMeta()).setColor(toColor(component));
    }

    private Color toColor(ColorComponent component) {
        int red = component.get("red").getAsInteger();
        int green = component.get("green").getAsInteger();
        int blue = component.get("blue").getAsInteger();
        return Color.fromRGB(red, green, blue);
    }
}
