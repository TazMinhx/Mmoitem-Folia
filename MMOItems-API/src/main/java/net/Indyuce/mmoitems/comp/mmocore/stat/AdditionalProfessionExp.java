package net.Indyuce.mmoitems.comp.mmocore.stat;

import net.Indyuce.mmocore.api.player.stats.StatType;
import net.Indyuce.mmocore.experience.Profession;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

@HasCategory(cat = "mmocore_professions")
public class AdditionalProfessionExp extends DoubleStat {
    public AdditionalProfessionExp(@NotNull Profession profession) {
        super((StatType.ADDITIONAL_EXPERIENCE.name() + '_' + profession.getId()).replace('-', '_').replace(' ', '_').toUpperCase(Locale.ROOT),
                Material.EXPERIENCE_BOTTLE,
                profession.getName() + " Additional Experience",
                "Additional experience percentage granted to MMOCore profession " + profession.getName() + ".",
                new String[]{"!block", "all"});
    }
}
