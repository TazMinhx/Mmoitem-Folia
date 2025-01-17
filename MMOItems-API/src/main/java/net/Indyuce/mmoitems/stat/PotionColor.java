package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.composite.ColorComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.meta.PotionMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "item")
public class PotionColor extends ItemStat<ColorComponent> {
    public PotionColor() {
        super("POTION_COLOR", null);

        setComponentType(ObjectComponentType.color()
                .implementation(ColorComponent::new)
                .name("Potion Color")
                .icon(Material.POTION)
                .trimdesc("The potion of your color. It is purely a cosmetic option and has no effect whatsoever on the potion effects.")
                .build());

        setCompatibleMaterials(Material.POTION, Material.SPLASH_POTION, Material.LINGERING_POTION, Material.TIPPED_ARROW);

        // Saved in the potion item meta
        setItemMetaSaved(true);
    }

    @Nullable
    @Override
    public ColorComponent read(ReadMMOItem mmoitem) {
        if (!(mmoitem.getNBT().getItem().getItemMeta() instanceof PotionMeta))
            return null;

        final Color color = ((PotionMeta) mmoitem.getNBT().getItem().getItemMeta()).getColor();
        return color == null ? null : new ColorComponent(color);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ColorComponent component) {
        if (builder.getItemStack().getType().name().contains("POTION") || builder.getItemStack().getType() == Material.TIPPED_ARROW)
            ((PotionMeta) builder.getMeta()).setColor(component.toColor());
    }
}
