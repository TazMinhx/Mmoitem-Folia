package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.UtilityMethods;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;

/**
 * @see net.Indyuce.mmoitems.api.interaction.weapon.untargeted.lute.LuteAttackHandler
 */
@Deprecated(forRemoval = true)
@HasCategory(cat = "abilities")
public class LuteAttackSoundStat extends StringStat implements GemStoneStat {
    public LuteAttackSoundStat() {
        super("LUTE_ATTACK_SOUND", new String[]{"lute"});

        setComponentType(StringComponentType.init()
                .adaptor(UtilityMethods::enumName)
                .icon(Material.GOLDEN_HORSE_ARMOR)
                .name("Lute Attack Sound")
                .trimdesc("The sound played when performing a basic attack with this lute.")
                .build());

        setDisplayInLore(false);
    }
}
