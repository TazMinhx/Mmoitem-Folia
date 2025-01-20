package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.element.Element;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.NumberComponent;
import net.Indyuce.mmoitems.stat.component.model.builtin.NumberModel;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.stat.yaml.SyntaxAdapter;
import net.Indyuce.mmoitems.util.ElementStatType;
import org.apache.commons.lang.Validate;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "elements")
public class ElementalStat extends DoubleStat {
    private final Element element;
    private final ElementStatType statType;

    public ElementalStat(Element element, ElementStatType statType) {
        super(statType.getConcatenatedTagPath(element),
                element.getIcon(),
                String.format("%s %s", element.getName(), statType.getName()),
                "Elemental stat.",
                new String[]{"equipment", "ornament", "gem_stone"});

        this.element = element;
        this.statType = statType;

        setRemoveOnReload(true);

        registerAlternateYAMLSyntax(ALTERNATE_SYNTAX);
    }

    @BackwardsCompatibility(version = "7.0")
    public static final SyntaxAdapter ALTERNATE_SYNTAX = new SyntaxAdapter("element", (container, obj) -> {
        Validate.isTrue(obj instanceof ConfigurationSection, "Not a configuration section");

        ConfigurationSection config = (ConfigurationSection) obj;
        for (Element element : Element.values())
            for (ElementStatType statType : ElementStatType.values()) {
                final String path = statType.getConcatenatedConfigPath(element);
                if (!config.contains(path)) continue;

                String statId = statType.getConcatenatedTagPath(element); //
                ItemStat<NumberComponent> stat = (ItemStat<NumberComponent>) MMOItems.plugin.getStats().get(statId);
                Validate.notNull(stat, "Could not find elemental stat with ID '" + statId + "'");

                NumberModel model = new NumberModel(new NumericStatFormula(config.get(path)));
                container.setModel(stat, model);
            }
    });

    @Override
    @BackwardsCompatibility(version = "unspecified")
    public void readTranslationFile(@NotNull ConfigurationSection translationFile) {
        String ifError = String.format("<TranslationNotFound:%s_%s>", element.getId(), statType.lowerCaseName());

        // Up-to-date code
        Object configObject = translationFile.get("element");
        if (configObject instanceof ConfigurationSection) {
            parseAndSetGeneralStatFormat(((ConfigurationSection) configObject).getString(statType.lowerCaseName(), ifError));
        }

        // LEGACY CODE
        else {
            parseAndSetGeneralStatFormat(translationFile.getString("elemental-" + statType.lowerCaseName(), ifError));
        }
    }

    private void parseAndSetGeneralStatFormat(@NotNull String format) {
        generalStatFormat = format.replace("{color}", element.getColor()).replace("{icon}", element.getLoreIcon()).replace("{element}", element.getName());
    }
}
