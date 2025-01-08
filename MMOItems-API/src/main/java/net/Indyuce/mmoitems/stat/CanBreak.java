package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.MaterialComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@HasCategory(cat = "misc")
@VersionDependant(version = {1, 20, 6})
public class CanBreak extends ItemStat<ArrayComponent<MaterialComponent>> {
    public CanBreak() {
        super("CAN_BREAK", new String[]{"tool"});

        setComponentType(ArrayComponentType.arrayOf(MaterialComponent.Type.init().build())
                .icon(Material.IRON_PICKAXE)
                .name("Can Break?")
                .trimDescription("The list of materials that this item can break. This restriction only applies to adventure mode.")
                .build());
    }

    @Nullable
    @Override
    public ArrayComponent<MaterialComponent> read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<MaterialComponent> component) {

        // Convert to list of materials
        List<Material> materials = new ArrayList<>(component.getComponents().size());
        for (MaterialComponent subcomp : component.getComponents())
            materials.add(subcomp.getMaterial());

        builder.addFutureAction(nbt -> nbt.setCanMine(materials)); // Register to item meta

        writeJsonToNbt(builder, component);
    }
}
