package net.Indyuce.mmoitems.stat.syntax;

import io.lumine.mythic.lib.element.Element;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.component.model.builtin.DoubleModel;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.ElementStatType;
import org.apache.commons.lang.Validate;
import org.bukkit.configuration.ConfigurationSection;

public class SyntaxAdapters {

    public static final SyntaxAdapter ELEMENTS = new SyntaxAdapter("element", (baseData, obj) -> {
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

                    baseData.put(stat, new DoubleModel(formula));
                }
            }
    });

    /*
    public static final SyntaxAdapter RESTORE = new SyntaxAdapter("restore", (baseData, obj) -> {
        Validate.isTrue(obj instanceof ConfigurationSection, "Not a configuration section");

        ConfigurationSection config = (ConfigurationSection) obj;

        Object mana = config.get("mana");
        if (mana != null) obj
        if (config.get("mana"))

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
    */

}
