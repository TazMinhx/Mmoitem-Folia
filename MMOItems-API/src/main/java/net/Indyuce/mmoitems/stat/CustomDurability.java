package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import org.bukkit.Material;

/**
 * Internal stat used to save the item's current custom durability.
 * <p>
 * This fixes a bug where every time the player would apply a gem,
 * or basically rebuild the item using MMOItemBuilder, the custom
 * durability bar would always reset to 100%.
 * <p>
 * Items with no MMOITEMS_DURABILITY tag yet means that they still
 * have full durability
 *
 * @author indyuce
 */
@HasCategory(cat = "durability")
public class CustomDurability extends IntegerStat {
    public CustomDurability() {
        super("DURABILITY", new String[]{"!block", "all"});

        setComponentType(NumberComponentType.integer()
                .internal(true)
                .icon(Material.SHEARS)
                .name("Custom Durability")
                .trimdesc("Amount of custom durability your item has.")
                .build());

        setDisplayInLore(false);
    }
}
