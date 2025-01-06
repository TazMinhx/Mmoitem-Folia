package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.UtilityMethods;
import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.item.SupportedNBTTagValues;
import io.lumine.mythic.lib.gson.*;
import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.model.builtin.DoubleModel;
import net.Indyuce.mmoitems.stat.component.model.builtin.ObjectModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.data.AbilityData;
import net.Indyuce.mmoitems.stat.data.AbilityListData;
import net.Indyuce.mmoitems.stat.data.random.RandomAbilityData;
import net.Indyuce.mmoitems.stat.data.random.RandomAbilityListData;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@HasCategory(cat = "abilities")
public class Abilities extends ItemStat<RandomAbilityListData, AbilityListData> {
    public Abilities() {
        super("ABILITY", new String[]{"!block", "all"});

        ComponentType<?, ?> modifierMapType = ObjectComponentType.object()
                .build();

        ComponentType<?, ?> abilityType = ObjectComponentType.object()
                .addField("ability", StringComponentType.skillHandler()
                        .setIcon(Material.FIRE_CHARGE)
                        .setName("Ability").build())
                .addField("mode", StringComponentType.triggerType()
                        .setIcon(Material.COMMAND_BLOCK_MINECART)
                        .setName("Trigger").build())
                .addField("modifiers", modifierMapType)
                .setIcon(Material.FIRE_CHARGE)
                .setName(obj -> {
                    // UI render name of ability
                    Model<?> abilitySubcomponent = obj.getModel("ability");
                    if (abilitySubcomponent == null) return "No Ability";

                    StringComponent asModel = (StringComponent) abilitySubcomponent;
                    return String.format("Ability: %s", UtilityMethods.enumName(asModel.toString()));
                })
                .setLore(obj -> {
                    List<String> lore = new ArrayList<>();

                    Model<?> mode = obj.getModel("mode");
                    if (mode != null) {
                        lore.add("");
                        lore.add("Cast Mode: " + ((StringComponent) mode).getValue());
                    }

                    Model<?> modifierMap = obj.getModel("modifiers");
                    if (modifierMap != null) {
                        ObjectModel asModel = (ObjectModel) modifierMap;
                        asModel.getComponents().forEach((key, comp) -> {
                            lore.add("");
                            lore.add("* " + key + ": " + ((DoubleModel) comp).getFormula().toString());
                        });
                    }

                    return lore;
                })
                //.setFlattened(true)
                .build();

        setComponentType(ArrayComponentType.arrayOf(abilityType)
                .setActionLoreTags("Left click to edit abilities.", "Right click to remove all abilities.")
                .setIcon(Material.FIRE_CHARGE)
                .setName("Abilities")
                .trimLore("Make your item cast amazing abilities to kill monsters or buff yourself. Abilities can be actively cast, set on a timer or triggered by specific world events. Custom abilities can be created using MythicLib, MythicMobs, Fabled...")
                .build());

        // TODO config syntax adapter needed
    }

    @Override
    public RandomAbilityListData whenInitialized(Object object) {
        Validate.isTrue(object instanceof ConfigurationSection, "Must specify a valid config section");
        ConfigurationSection config = (ConfigurationSection) object;
        RandomAbilityListData list = new RandomAbilityListData();

        for (String key : config.getKeys(false))
            list.add(new RandomAbilityData(config.getConfigurationSection(key)));

        return list;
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
        item.addItemTag(getAppliedNBT(data));
    }

    @NotNull
    @Override
    public ArrayList<ItemTag> getAppliedNBT(@NotNull AbilityListData data) {

        // Make Array
        ArrayList<ItemTag> ret = new ArrayList<>();

        // Convert to JSON
        JsonArray jsonArray = new JsonArray();
        for (AbilityData ab : data.getAbilities()) {
            jsonArray.add(ab.toJson());
        }

        // Put
        ret.add(new ItemTag(getNBTPath(), jsonArray.toString()));

        return ret;
    }

    @NotNull
    @Override
    public AbilityListData getClearStatData() {
        return new AbilityListData();
    }

    @Override
    public void whenLoaded(@NotNull ReadMMOItem mmoitem) {

        // Get tags
        ArrayList<ItemTag> relevantTags = new ArrayList<>();

        if (mmoitem.getNBT().hasTag(getNBTPath()))
            relevantTags.add(ItemTag.getTagAtPath(getNBTPath(), mmoitem.getNBT(), SupportedNBTTagValues.STRING));

        AbilityListData data = getLoadedNBT(relevantTags);

        // Valid?
        if (data != null) {

            // Set
            mmoitem.setData(this, data);
        }
    }

    @Nullable
    @Override
    public AbilityListData getLoadedNBT(@NotNull ArrayList<ItemTag> storedTags) {

        // Get Json Array thing
        ItemTag jsonCompact = ItemTag.getTagAtPath(getNBTPath(), storedTags);

        // Found?
        if (jsonCompact != null) {

            // Attempt to parse
            try {

                // New ablity list data
                AbilityListData list = new AbilityListData();
                JsonArray ar = new JsonParser().parse((String) jsonCompact.getValue()).getAsJsonArray();

                // Convert every object into an ability
                for (JsonElement e : ar) {

                    // For every object
                    if (e.isJsonObject()) {

                        // Get as object
                        JsonObject obj = e.getAsJsonObject();

                        // Add to abilit list
                        list.add(new AbilityData(obj));
                    }
                }

                // Well that mus thave worked aye?
                return list;

            } catch (JsonSyntaxException | IllegalStateException exception) {
                /*
                 * OLD ITEM WHICH MUST BE UPDATED.
                 */
            }
        }

        // Did not work out
        return null;
    }
}
