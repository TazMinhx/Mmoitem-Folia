package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.comp.adventure.AdventureParser;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.ItemTier;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.history.HistoryPolicy;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "tooltip")
public class DisplayName extends StringStat {

    public DisplayName() {
        super("NAME", null);

        setComponentType(StringComponentType.init()
                .icon(Material.NAME_TAG)
                .name("Display Name")
                .trimdesc("The item display name.")
                .build());

        setHistoryPolicy(HistoryPolicy.SAVE_EMPTY);

        setGemstoneTransferrable(false);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull StringComponent component) {

        // Make sure stat history exists
        // TODO remove?
        builder.getMMOItem().computeStatHistory(this);

        // Get prefixes and suffixes
        ArrayComponent<StringComponent> prefixes = builder.getMMOItem().getComponent(ItemStats.NAME_PREFIXES);
        ArrayComponent<StringComponent> suffixes = builder.getMMOItem().getComponent(ItemStats.NAME_SUFFIXES);

        final ItemTier tier = builder.getMMOItem().getTier();
        final AdventureParser parser = MythicLib.plugin.getAdventureParser();
        String format = bakeName(component, prefixes, suffixes);

        // Some built-in placeholders
        format = format.replace("<tier-name>", tier != null ? parser.stripColors(tier.getUnparsedName()) : "")
                .replace("<tier-color>", tier != null ? parser.lastColor(tier.getUnparsedName(), true) : "&f")
                .replace("<tier-color-cleaned>", tier != null ? parser.lastColor(tier.getUnparsedName(), false) : "");

        // Is this upgradable?
        format = cropUpgrade(format);
        if (builder.getMMOItem().hasUpgradeTemplate())
            format = appendUpgradeLevel(format, builder.getMMOItem().getUpgradeLevel());

        builder.getMeta().setDisplayName(format);

        // Add NBT
        writeStringToNbt(builder, component);
    }

    @NotNull
    private String bakeName(
            @NotNull StringComponent mainName,
            @Nullable ArrayComponent<StringComponent> prefixes,
            @Nullable ArrayComponent<StringComponent> suffixes
    ) {
        StringBuilder sb = new StringBuilder();

        // Append prefixes
        if (prefixes != null) for (StringComponent prefix : prefixes) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(prefix);
        }

        // Append main name
        if (!sb.isEmpty()) sb.append(' ');
        sb.append(mainName.getValue());

        // Append suffixes
        if (suffixes != null) for (StringComponent suffix : suffixes) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(suffix);
        }

        return sb.toString();
    }

    @NotNull
    String cropUpgrade(@NotNull String format) {
        String suffix = MMOItems.plugin.getConfig().getString("item-upgrading.name-suffix", " &8(&e+#lvl#&8)");
        if (suffix == null || suffix.isEmpty())
            return format;

        //MMOItems.getConsole().sendMessage("Level " + upgradeLevel);
        //MMOItems.getConsole().sendMessage("Format " + format);


        // Crop lvl
        int lvlOFFSET = suffix.indexOf("#lvl#");
        if (lvlOFFSET < 0)
            return format;
        String sB4 = suffix.substring(0, lvlOFFSET);
        String aFt = suffix.substring(lvlOFFSET + "#lvl#".length());
        String sB4_alt = sB4.replace("+", "-");
        String aFt_alt = aFt.replace("+", "-");

        // Remove it
        if (format.contains(sB4)) {

            // Get offsets
            int sB4_offset = format.indexOf(sB4);
            int aFt_offset = format.lastIndexOf(aFt);

            // No after = to completion
            if (aFt_offset < 0) {
                aFt_offset = format.length();
            } else {
                aFt_offset += aFt.length();
            }

            // Remove that
            String beforePrefix = format.substring(0, sB4_offset);
            String afterPrefix = format.substring(aFt_offset);

            // Replace
            format = beforePrefix + afterPrefix;
        }

        // Remove it
        if (format.contains(sB4_alt)) {

            // Get offsets
            int sB4_offset = format.indexOf(sB4_alt);
            int aFt_offset = format.lastIndexOf(aFt_alt);

            // No after = to completion
            if (aFt_offset < 0) {
                aFt_offset = format.length();
            } else {
                aFt_offset += aFt_alt.length();
            }

            // Remove that
            String beforePrefix = format.substring(0, sB4_offset);
            String afterPrefix = format.substring(aFt_offset);

            // Replace
            format = beforePrefix + afterPrefix;
        }

        /*/ Bake old indices for removal
        ArrayList<String> oldSuffixii = new ArrayList<>(); boolean negativity = false;
        if (upgradeLevel < 0) { upgradeLevel = -upgradeLevel; negativity = true; }
        for (int i = upgradeLevel + 3; i >= 1; i--) {
            if (negativity) {
                oldSuffixii.add(levelPrefix(suffix, -i));
            } else {
                oldSuffixii.add(levelPrefix(suffix, i)); } }
        for (String str : oldSuffixii) {

            //MMOItems.getConsole().sendMessage("Found " + str);

            // Remove the one with color parsed from the current name
            format = format.replace(str, "");

            //MMOItems.getConsole().sendMessage("Edited " + format);
        } //*/

        //MMOItems.getConsole().sendMessage("Final " + format);

        return format;
    }

    @NotNull
    public static String appendUpgradeLevel(@NotNull String format, int lvl) {
        String suffix = MMOItems.plugin.getConfig().getString("item-upgrading.name-suffix");
        if (suffix != null && lvl != 0) {
            String actSuffix = levelPrefix(suffix, lvl);
            return format + actSuffix;
        }
        return format;
    }

    @NotNull
    public static String levelPrefix(@NotNull String template, int toLevel) {
        return template
                .replace("#lvl#", String.valueOf(toLevel))
                .replace("+-", "-");
    }

    @Nullable
    @Override
    public StringComponent read(ReadMMOItem mmoitem) {
        return super.read(mmoitem);

        /*

        TODO allow for name edition etc etc.
        // Get tags
        ArrayList<ItemTag> relevantTags = new ArrayList<>();
        boolean stored = false;
        ItemTag mainName = ItemTag.getTagAtPath(getNBTPath(), mmoitem.getNBT(), SupportedNBTTagValues.STRING);

        //NME//MMOItems.log("\u00a7b\u00a2\u00a2\u00a2\u00a77 Loading name of \u00a7b" + mmoitem.getType() + " " + mmoitem.getId());

        if (mainName != null) {

            // Ah yes
            ItemTag prefixes = ItemTag.getTagAtPath(getNBTPath() + "_PRE", mmoitem.getNBT(), SupportedNBTTagValues.STRING);
            ItemTag suffixes = ItemTag.getTagAtPath(getNBTPath() + "_SUF", mmoitem.getNBT(), SupportedNBTTagValues.STRING);
            relevantTags.add(mainName);
            relevantTags.add(prefixes);
            relevantTags.add(suffixes);

            // No need to evaluate anvil changes if the item has no display name
            if (mmoitem.getNBT().getItem().getItemMeta().hasDisplayName()) {
                stored = true;
            }

        } else {

            // No need to continue if the item has no display name
            if (!mmoitem.getNBT().getItem().getItemMeta().hasDisplayName()) {
                return;
            }

            //NME//MMOItems.log("\u00a7a\u00a2\u00a2\u00a2\u00a77 Older item, decrypting as main name as:\u00a7f " + cropUpgrade(mmoitem.getNBT().getItem().getItemMeta().getDisplayName()));

            // Add sole tag
            relevantTags.add(new ItemTag(getNBTPath(), cropUpgrade(mmoitem.getNBT().getItem().getItemMeta().getDisplayName())));
        }

        // Use that
        NameData bakedData = (NameData) getLoadedNBT(relevantTags);

        // Valid?
        if (bakedData != null) {

            //NME//MMOItems.log("\u00a7e\u00a2\u00a2\u00a2\u00a77 Built:\u00a7f " + bakedData.toString());
            /*
             * Suppose we expect an item name with prefixes and suffixes,
             * well, removing those should leave the bare name, right?
             *
             * If the player has renamed their item, this bare name will be somewhat
             * different, and this is where those changes are updated.
             *

            @Nullable String itemName = null;
            if (stored) {

                // Could the player have renamed?
                itemName = mmoitem.getNBT().getItem().getItemMeta().getDisplayName();
                String colorless = ChatColor.stripColor(itemName);

                //NME//MMOItems.log("\u00a7b\u00a2\u00a2\u00a2\u00a77 Comparing: " + itemName + " | " + colorless);
                // By player
                if (!itemName.equals(colorless)) {
                    //NME//MMOItems.log("\u00a7b\u00a2\u00a2\u00a2\u00a77 Not anvil");
                    itemName = null;

                } else {
                    //NME//MMOItems.log("\u00a7b\u00a2\u00a2\u00a2\u00a77 Replaced main with \u00a7b " + itemName);
                    bakedData.setString(itemName);
                }

            }

            // Set
            mmoitem.setData(this, bakedData);

            // Update in SH. Must happen after setting the data
            if (stored && itemName != null) {

                // History not prematurely loaded?
                if (!mmoitem.hasStatHistory(this)) {

                    // Also load history :think ing:
                    ItemTag hisTag = ItemTag.getTagAtPath(ItemStackBuilder.history_keyword + getId(), mmoitem.getNBT(), SupportedNBTTagValues.STRING);

                    if (hisTag != null) {

                        // Aye
                        StatHistory hist = StatHistory.fromNBTString(mmoitem, (String) hisTag.getValue());

                        // History valid? Record
                        if (hist != null) {

                            // Original Data
                            NameData og = (NameData) hist.getOriginalData();

                            // Overwrite
                            og.setString(itemName);

                            // Load its stat history
                            mmoitem.setStatHistory(this, hist);

                            //NME//MMOItems.log("\u00a7b\u00a2\u00a2\u00a2\u00a77 Name History:");
                            //NME//hist.log();
                        }
                    }
                }
            }
        }*/
    }
}
