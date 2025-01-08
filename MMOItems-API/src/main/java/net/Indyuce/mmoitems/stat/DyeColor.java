package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.data.type.StatData;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

@HasCategory(cat = "item")
public class DyeColor extends ItemStat<ObjectComponent> {
    public DyeColor() {
        super("DYE_COLOR", null);

        setComponentType(ObjectComponentType.color()
                .icon(Material.RED_DYE)
                .name("Dye Color")
                .trimDescription("Sets the dye color of leather player armor and leather horse armor, in RGB (red, green, blue) format.")
                .build());

        setCompatibleMaterials(Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS, Material.LEATHER_HORSE_ARMOR);

        // Saved in leather armor meta
        setItemMetaSaved(true);
    }

    @Nullable
    @Override
    public ObjectComponent read(ReadMMOItem mmoitem) {

        // Actually ignore the NBT item altogether, we're looking at its colour this time
        ItemMeta iMeta = mmoitem.getNBT().getItem().getItemMeta();

        if (iMeta instanceof LeatherArmorMeta) {

            // Make a tag with thay colour property
            ArrayList<ItemTag> relevantTags = new ArrayList<>();

            // Kreate and Add
            relevantTags.add(new ItemTag(getNBTPath(), ((LeatherArmorMeta) iMeta).getColor()));

            // Cook
            StatData data = getLoadedNBT(relevantTags);

            // Put if nonull
            if (data != null) {
                mmoitem.setData(this, data);
            }
        }

        return null;

    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ObjectComponent component) {
        if (builder.getMeta() instanceof LeatherArmorMeta)
            ((LeatherArmorMeta) builder.getMeta()).setColor(toColor(component));
    }

    private Color toColor(ObjectComponent component) {
        int red = component.get("red").getAsInteger();
        int green = component.get("green").getAsInteger();
        int blue = component.get("blue").getAsInteger();
        return Color.fromRGB(red, green, blue);
    }
}
