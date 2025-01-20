package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.AbilityComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.model.builtin.NumberModel;
import net.Indyuce.mmoitems.stat.component.model.builtin.ObjectModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.*;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@HasCategory(cat = "abilities")
public class Abilities extends ItemStat<ArrayComponent<AbilityComponent>> {
    public Abilities() {
        super("ABILITY", new String[]{"!block", "all"});

        ComponentType<?, ?> abilityType = ObjectComponentType.init()
                .implementation(AbilityComponent::new)

                .addField("Id", "type", StringComponentType.skillHandler()
                        .icon(Material.FIRE_CHARGE)
                        .name("Ability").build())

                .addField("CastMode", "mode", StringComponentType.triggerType()
                        .icon(Material.COMMAND_BLOCK_MINECART)
                        .name("Trigger").build())

                .addField("Modifiers", MapComponentType.mapOf(NumberComponentType.decimal().build())
                        .validateConfigKeys(str -> !str.equals("mode") && !str.equals("type")) // Syntax backwards compatibility
                        .name("Ability Modifiers")
                        .icon(Material.BLAZE_POWDER)
                        .trimdesc("Edit cooldown, mana usage, damage dealt, duration... or any other numerical parameter of your skill.")
                        .flattened(true) // Syntax backwards compatibility
                        .build())

                .icon(Material.FIRE_CHARGE)
                .name(obj -> {
                    // UI render name of ability
                    Model<?> abilitySubcomponent = obj.getModel("ability");
                    if (abilitySubcomponent == null) return "No Ability";

                    StringComponent asModel = (StringComponent) abilitySubcomponent;
                    return String.format("Ability: %s", UtilityMethods.enumName(asModel.toString()));
                })
                .description(obj -> {
                    List<String> lore = new ArrayList<>();

                    Model<?> mode = obj.getModel("mode");
                    if (mode != null) {
                        lore.add("");
                        lore.add("Cast Mode: " + ((StringComponent) mode).getValue());
                    }

                    Model<?> modifierMap = obj.getModel("modifiers");
                    if (modifierMap != null) {
                        ObjectModel asModel = (ObjectModel) modifierMap;
                        asModel.getModels().forEach((key, comp) -> {
                            lore.add("");
                            lore.add("* " + key + ": " + ((NumberModel) comp).getFormula().toString());
                        });
                    }

                    return lore;
                })
                .build();

        // TODO ui display rules

        setComponentType(ArrayComponentType.arrayOf(abilityType)
                .actionLoreTags("Left click to edit abilities.", "Right click to remove all abilities.")
                .icon(Material.FIRE_CHARGE)
                .name("Abilities")
                .trimdesc("Make your item cast amazing abilities to kill monsters or buff yourself. Abilities can be actively cast, set on a timer or triggered by specific world events. Custom abilities can be created using MythicLib, MythicMobs, Fabled...")
                .build());
    }

    private String generalFormat, modifierIfAny, modifierForEach, modifierSplitter, abilitySplitter, modifierNewLine;
    private boolean useAbilitySplitter;
    private int modifiersPerLine;

    @BackwardsCompatibility(version = "6.10")
    @Override
    public void readTranslationFile(@NotNull ConfigurationSection translationFile) {
        Object configObject = translationFile.get("ability");

        // Up to date code
        if (configObject instanceof ConfigurationSection) {
            final ConfigurationSection config = (ConfigurationSection) configObject;
            generalFormat = config.getString("general-format");
            modifierIfAny = config.getString("modifier-if-any", ""); // Backwards compatibility
            modifierNewLine = "\n" + config.getString("modifier-new-line", ""); // Backwards compatibility
            modifierForEach = config.getString("modifier-foreach");
            modifierSplitter = config.getString("modifier-splitter");
            abilitySplitter = config.getString("ability-splitter.format");
            useAbilitySplitter = config.getBoolean("ability-splitter.enabled");
            modifiersPerLine = config.getInt("modifiers-per-line");
        }

        // COMPATIBILITY CODE FOR MI <6.10
        else {
            generalFormat = translationFile.getString("ability-format");
            modifierIfAny = "\n";
            modifierNewLine = "\n";
            modifierForEach = translationFile.getString("ability-modifier");
            modifierSplitter = "";
            abilitySplitter = translationFile.getString("ability-splitter");
            useAbilitySplitter = abilitySplitter != null && !abilitySplitter.isEmpty();
            modifiersPerLine = 1;
        }
    }

    @Nullable
    @Override
    public ArrayComponent<AbilityComponent> read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<AbilityComponent> component) {
        writeJsonToNbt(builder, component);
    }

    /*
    TODO lore display rules
    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull AbilityListData data) {
        final List<String> abilityLore = new ArrayList<>();

        data.getAbilities().forEach(ability -> {
            final StringBuilder builder = new StringBuilder(generalFormat
                    .replace("{trigger}", MMOItems.plugin.getLanguage().getTriggerTypeName(ability.getTrigger()))
                    .replace("{ability}", ability.getAbility().getName()));

            if (!ability.getModifiers().isEmpty()) builder.append(modifierIfAny);

            boolean newLine = false;
            int lineCounter = 0;
            for (String modifier : ability.getModifiers()) {
                final String formattedValue = MythicLib.plugin.getMMOConfig().decimals.format(ability.getParameter(modifier));
                item.getLore().registerPlaceholder("ability_" + ability.getAbility().getHandler().getId().toLowerCase() + "_" + modifier, formattedValue);
                builder.append(newLine ? modifierNewLine : modifierSplitter);
                builder.append(modifierForEach
                        .replace("{modifier}", ability.getAbility().getParameterName(modifier))
                        .replace("{value}", formattedValue));
                newLine = false;
                lineCounter++;

                if (modifiersPerLine > 0 && lineCounter >= modifiersPerLine) {
                    lineCounter = 0;
                    newLine = true;
                }
            }

            abilityLore.add(builder.toString());

            if (useAbilitySplitter)
                abilityLore.add(abilitySplitter);
        });

        if (useAbilitySplitter && !abilityLore.isEmpty())
            abilityLore.remove(abilityLore.size() - 1);

        // Modify tags
        item.getLore().insert("abilities", abilityLore);
    }
    */
}
