package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringListStat;
import org.jetbrains.annotations.NotNull;

@BackwardsCompatibility(version = "7.0")
@HasCategory(cat = "tooltip")
public class DisplayNamePrefixes extends StringListStat implements GemStoneStat {
    public DisplayNamePrefixes() {
        super("NAME_PRE", null);

        setComponentType(ArrayComponentType.arrayOf(StringComponentType.init().build())
                .internal(true)
                .build());

        setDisplayInLore(false);
    }
}
