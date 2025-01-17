package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringListStat;

@BackwardsCompatibility(version = "7.0")
@HasCategory(cat = "tooltip")
public class DisplayNamePrefixes extends StringListStat {
    public DisplayNamePrefixes() {
        super("NAME_PRE", null);

        setComponentType(ArrayComponentType.arrayOf(StringComponentType.init().build())
                .internal(true)
                .build());

        setDisplayInLore(false);
        setGemstoneTransferrable(false);
    }
}
