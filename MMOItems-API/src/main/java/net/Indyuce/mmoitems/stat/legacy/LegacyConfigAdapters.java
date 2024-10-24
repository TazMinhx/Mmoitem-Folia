package net.Indyuce.mmoitems.stat.legacy;

import io.lumine.mythic.lib.element.Element;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.ElementStatType;
import org.apache.commons.lang.Validate;
import org.bukkit.configuration.ConfigurationSection;

public class LegacyConfigAdapters {

    public static final LegacyConfigAdapter ELEMENTS = new LegacyConfigAdapter("element", (baseData, obj) -> {
        Validate.isTrue(obj instanceof ConfigurationSection, "Not a configuration section");

        ConfigurationSection config = (ConfigurationSection) obj;
        for (Element element : Element.values())
            for (ElementStatType statType : ElementStatType.values()) {
                final String path = statType.getConcatenatedConfigPath(element);
                if (config.contains(path)) {
                    NumericStatFormula formula = new NumericStatFormula(config.get(path));
                    String statId = statType.getConcatenatedTagPath(element);
                    ItemStat<?, ?> stat = MMOItems.plugin.getStats().get(statId);
                    Validate.notNull(stat, "Could not find elemental stat with ID '" + statId + "'");
                    baseData.put(stat, formula);
                }
            }
    });
}
