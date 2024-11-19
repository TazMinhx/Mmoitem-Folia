package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.data.ColorData;
import net.Indyuce.mmoitems.stat.data.type.StatData;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.apache.commons.lang.Validate;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

@HasCategory(cat = "item")
public class DyeColor extends ItemStat<ColorData, ColorData> {
    public DyeColor() {
        super("DYE_COLOR", null, Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS, Material.LEATHER_HORSE_ARMOR);

        setComponentType(ObjectComponentType.color()
                //.setKey("DYE_COLOR")
                .setIcon(Material.RED_DYE)
                .setName("Dye Color")
                .trimLore("Sets the dye color of leather player armor and leather horse armor, in RGB (red, green, blue) format.")
                .build());
    }

    @Override
    public ColorData whenInitialized(Object object) {
        Validate.isTrue(object instanceof String, "Must specify a string");
        return new ColorData((String) object);
    }

    @NotNull
    @Override
    public ColorData getClearStatData() {
        return new ColorData(0, 0, 0);
    }

    @Override
    public void whenLoaded(@NotNull ReadMMOItem mmoitem) {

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
    }

    /**
     * For this specific stat, the NBT is not saved as a custom item, but as the color itself of the dyed item.
     * <p></p>
     * Just pass into here a unique ItemTag of path {@link #getNBTPath()} and of value {@link org.bukkit.Color},
     * which is unique because
     */
    @Nullable
    @Override
    public ColorData getLoadedNBT(@NotNull ArrayList<ItemTag> storedTags) {

        // Find tag
        ItemTag dyedColour = ItemTag.getTagAtPath(getNBTPath(), storedTags);

        // Found?
        if (dyedColour != null) {

            // Get that colour
            Color c = (Color) dyedColour.getValue();

            // Make and return thay colour data
            return new ColorData(c);
        }

        return null;
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull ColorData data) {

        // Only does anything if it is a colourable meta
        if (item.getMeta() instanceof LeatherArmorMeta) {

            // Just set the colour
            ((LeatherArmorMeta) item.getMeta()).setColor(data.getColor());
        }
    }

    /**
     * For this specific stat, the StatData is not saved as a custom NBT tag, but as the color itself of the dyed item.
     * <p></p>
     * Alas, this array <u>will</u> be empty. Check the colour of the item as a {@link LeatherArmorMeta} to read the value.
     */
    @NotNull
    @Override
    public ArrayList<ItemTag> getAppliedNBT(@NotNull ColorData data) {

        // No tags are added
        return new ArrayList<>();
    }
}
