package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.BooleanComponent;
import net.Indyuce.mmoitems.stat.type.BooleanStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Type of tag being applied onto the item does not match
 * component type, but it is still directly NBT mapped.
 *
 * @author Jules
 */
@HasCategory(cat = "item")
public class Unstackable extends BooleanStat {
    public Unstackable() {
        super("UNSTACKABLE", Material.CHEST_MINECART, "Unstackable",
                "This will make the item unable to be stacked with itself. On MC 1.20.5+ it is recommended to set the item max stack size to 1 instead, which utilizes a stable vanilla item tag.",
                null);
    }

    @Nullable
    @Override
    public BooleanComponent read(ReadMMOItem mmoitem) {
        // Type of tag being applied is not the same as component type
        String found = mmoitem.getNBT().getString(getNBTPath());
        return found != null && !found.isEmpty() ? new BooleanComponent(true) : null;
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull BooleanComponent component) {
        if (!component.getValue()) return;

        // Type of tag being applied is not the same as component type
        // We don't even care if it's not the same UUID as before! As long as it's unstackable
        builder.addItemTag(new ItemTag(getNBTPath(), UUID.randomUUID().toString()));
    }
}
