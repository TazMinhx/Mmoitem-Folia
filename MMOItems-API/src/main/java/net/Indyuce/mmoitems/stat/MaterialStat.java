package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.MaterialComponent;
import net.Indyuce.mmoitems.stat.data.MaterialData;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

@HasCategory(cat = "item")
public class MaterialStat extends ItemStat<MaterialData, MaterialData> {
    public MaterialStat() {
        super("MATERIAL", null);

        setComponentType(MaterialComponent.Type.init()
                //.setKey("MATERIAL")
                .setIcon(org.bukkit.Material.GRASS_BLOCK)
                .setName("Item Material")
                .trimLore("The material of your item. This option determines quite a lot of properties of your item, like durability, interactions with blocks etc. Therefore, you should use a material that makes sense with your item use case.")
                .build());
    }

    @Override
    public MaterialData whenInitialized(Object object) {
        Validate.isTrue(object instanceof String, "Must specify material name as string");
        return new MaterialData(Material.valueOf(((String) object).toUpperCase().replace("-", "_").replace(" ", "_")));
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull MaterialData data) {
        /*
         * material is handled directly in the MMOBuilder constructor, therefore
         * nothing needs to be done here
         */
    }

    @Override
    public void whenLoaded(@NotNull ReadMMOItem mmoitem) {
        mmoitem.setData(this, new MaterialData(mmoitem.getNBT().getItem().getType()));
    }

    @NotNull
    @Override
    public MaterialData getClearStatData() {
        return new MaterialData(Material.IRON_ORE);
    }

    /**
     * This stat is saved not as a custom tag, but as the vanilla material itself.
     * Alas this is an empty array
     */
    @NotNull
    @Override
    public ArrayList<ItemTag> getAppliedNBT(@NotNull MaterialData data) {
        return new ArrayList<>();
    }

    /**
     * This stat is saved not as a custom tag, but as the vanilla material itself.
     * Alas this method returns null.
     */
    @Nullable
    @Override
    public MaterialData getLoadedNBT(@NotNull ArrayList<ItemTag> storedTags) {
        return null;
    }
}
