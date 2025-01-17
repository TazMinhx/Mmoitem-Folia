package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.data.DoubleData;
import net.Indyuce.mmoitems.stat.history.HistoryPolicy;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import org.bukkit.Material;
import org.bukkit.inventory.meta.Damageable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Item damage is the item's vanilla damage. This is not the item's current
 * durability, these two values are linked by the following formula:
 * `max_durability = durability + damage`
 * <p>
 *
 * @author indyuce
 * @implNote Due to 1.20.5+ modifying the location of many vanilla tags,
 *         all version-friendly implementations must use ItemMeta methods.
 */
@HasCategory(cat = "durability")
public class ItemDamage extends IntegerStat {
    public ItemDamage() {
        super("ITEM_DAMAGE", Material.FISHING_ROD, "Base Item Damage", "Default item damage. This does &cNOT &7impact the item's max durability.", null);

        setLegacyLanguagePath("durability");
        setItemMetaSaved(true);
        setHistoryPolicy(HistoryPolicy.NONE);
        setGemstoneTransferrable(false);
    }

    @Nullable
    @Override
    public IntegerComponent read(ReadMMOItem mmoitem) {
        if (!(mmoitem.getNBT().getItem().getItemMeta() instanceof Damageable)) return null;

        final int dmg = ((Damageable) mmoitem.getNBT().getItem().getItemMeta()).getDamage();
        return dmg > 0 ? new IntegerComponent(dmg) : null;
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull IntegerComponent component) {
        if (builder.getMeta() instanceof Damageable && component.getValue() > 0)
            ((Damageable) builder.getMeta()).setDamage(component.getValue());
    }

    @Override
    public void whenPreviewed(@NotNull ItemStackBuilder item, @NotNull DoubleData currentData, @NotNull NumericStatFormula templateData) throws IllegalArgumentException {
        previewPlaceholderTodo(item);
    }
}
