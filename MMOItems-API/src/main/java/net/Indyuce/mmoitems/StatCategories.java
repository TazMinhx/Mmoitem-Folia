package net.Indyuce.mmoitems;

import net.Indyuce.mmoitems.stat.category.StatCategory;

public class StatCategories {
    public static final StatCategory
            NONE = new StatCategory("NONE", "Anything Else!", "No Category"),
            MISC = new StatCategory("MISC", "Miscellaneous", "Miscellaneous"),
            RARITY = new StatCategory("RARITY", "Rarity", "Rarity"),
            TEMPLATE_OPTION = new StatCategory("TEMPLATE_OPTION", "Template Options", "Template Option"),
            SOULBOUND = new StatCategory("SOULBOUND", "Soulbound", "Soulbound"),
            ELEMENTS = new StatCategory("ELEMENTS", "Elements", "Elements", true),
            TOOLS = new StatCategory("TOOLS", "Tools", "Tools"),
            VANILLA_ATTRIBUTE = new StatCategory("VANILLA_ATTRIBUTE", "Vanilla Attributes", "Vanilla Attribute"),
            OFFENSE = new StatCategory("OFFENSE", "Offense", "Offense"),
            MISC_STATS = new StatCategory("MISC_STATS", "Misc Stats", "Misc Stats"),
            RANGED_WEAPONS = new StatCategory("RANGED_WEAPONS", "Ranged Weapons", "Ranged Weapons"),
            CUSTOM = new StatCategory("CUSTOM", "Custom Stat", "Custom Stat"),
            BLOCKS = new StatCategory("BLOCKS", "Blocks", "Blocks"),
            RESOURCES = new StatCategory("RESOURCES", "Resources", "Resources"),
            DAMAGE_MITIGATION = new StatCategory("DAMAGE_MITIGATION", "Damage Mitigation", "Damage Mitigation"),
            REQUIREMENT = new StatCategory("REQUIREMENT", "Item Requirements", "Item Requirement"),
            USE_COST = new StatCategory("USE_COST", "Item Costs", "Use Cost"),
            UPGRADING = new StatCategory("UPGRADING", "Upgrading", "Upgrading"),
            DURABILITY = new StatCategory("DURABILITY", "Durability", "Durability"),
            CONSUMABLES = new StatCategory("CONSUMABLES", "Consumables", "Consumables"),
            GEM_STONES = new StatCategory("GEM_STONES", "Gem Stones", "Gem Stones"),
            SKINS = new StatCategory("SKINS", "Item Skins", "Skins"),
            ABILITIES = new StatCategory("ABILITIES", "Actions, Scripts & Abilities", "Actions & Abilities"),
            TOOLTIP = new StatCategory("TOOLTIP", "Tooltips", "Tooltips"),
            GENERAL = new StatCategory("GENERAL", "General", "General"),
            SPECIAL = new StatCategory("SPECIAL", "Special", "Special"),
            TOGGLES = new StatCategory("TOGGLES", "Toggles", "Toggles"),
            SOUNDS = new StatCategory("SOUNDS", "Sounds", "Item Sounds"),
            MMOCORE_PROFESSIONS = new StatCategory("MMOCORE_PROFESSIONS", "MMOCore Professions", "MMOCore Professions", true),
            MMOCORE_ATTRIBUTES = new StatCategory("MMOCORE_ATTRIBUTES", "MMOCore Attributes", "MMOCore Attributes", true),
            ITEM = new StatCategory("ITEM", "Item & Texture", "Item & Texture");

           /* NONE = new StatCategory("NONE", "Anything Else!", "No Category"),
            NONE = new StatCategory("NONE", "Anything Else!", "No Category"),
            NONE = new StatCategory("NONE", "Anything Else!", "No Category");*/
}
