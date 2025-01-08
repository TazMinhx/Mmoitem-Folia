package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.MaterialComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "skins")
public class CompatibleMaterials extends ItemStat<ArrayComponent<MaterialComponent>> {
    public CompatibleMaterials() {
        super("COMPATIBLE_MATERIALS", new String[]{"skin"});

        setComponentType(ArrayComponentType.arrayOf(MaterialComponent.Type.init().build())
                .icon(Material.COMMAND_BLOCK)
                .name("Compatible Materials")
                .trimDescription("The item materials this skin is compatible with.")
                .build());

        // hard to display.
        setDisplayInLore(false);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<MaterialComponent> component) {
        writeJsonToNbt(builder, component);
    }

    @Nullable
    @Override
    public ArrayComponent<MaterialComponent> read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }
}
