package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.IntegerStat;

@HasCategory(cat = "rarity")
public class ItemLevel extends IntegerStat {
    public ItemLevel() {
        super("ITEM_LEVEL", null);

        setComponentType(NumberComponentType.integer()
                .internal(true)
                .build());

        // Can display in lore just fine
        setGemstoneTransferable(false);
    }
}
