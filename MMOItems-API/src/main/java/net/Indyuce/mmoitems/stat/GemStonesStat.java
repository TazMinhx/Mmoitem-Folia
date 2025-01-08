package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.util.AltChar;
import io.lumine.mythic.lib.gson.JsonElement;
import io.lumine.mythic.lib.gson.JsonParser;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.gui.edition.EditionInventory;
import net.Indyuce.mmoitems.input.LegacyItemInputHandler;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.data.GemSocketsData;
import net.Indyuce.mmoitems.stat.data.GemstoneData;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.apache.commons.lang.Validate;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * List of gemstones applied onto an item
 */
@HasCategory(cat = "gem_stones")
public class GemStonesStat extends ItemStat<GemSocketsData, GemSocketsData> {
    public GemStonesStat() {
        super("GEM_STONES", new String[]{"!gem_stone", "equipment", "ornament"});

        /*
            private final String name;
            private final UUID historicUUID;       History
            private final String mmoitemType;
            private final String mmoitemID;

            @Nullable private String socketColor;
            @Nullable private Integer levelPut;
         */

        setComponentType(ArrayComponentType.arrayOf(ObjectComponentType.init()
                        .addField("Name", StringComponentType.init().build())
                        .addField("Level", NumberComponentType.integer().build())
                        .addField("Color", StringComponentType.init().build())
                        .addField("History", StringComponentType.init().build()) // No validation required
                        .addField("Type", StringComponentType.init().build()) // No validation required
                        .addField("ID", StringComponentType.init().build())
                        .build())
                .build());

        // Not to be displayed
        setInternal(true);
    }

    @Nullable
    @Override
    public StatComponent read(ReadMMOItem mmoitem) {
        String match = mmoitem.getNBT().getString("MMOITEMS_GEM_STONES");
        if (match == null || match.isEmpty()) return null;

        // [Legacy NBT format]
        // Gem sockets used to be saved at the same location as applied gemstone data.
        // This is no longer the case, but such script is still needed to process older items.
        JsonElement parsed = JsonParser.parseString(match);
        if (parsed.isJsonObject()) {
            JsonElement element = parsed.getAsJsonObject().get("Gemstones");
            return getComponentType().fromJson(element);
        }

        return getComponentType().fromJson(parsed);
    }

    @Override
    @SuppressWarnings("unchecked")
    public GemSocketsData whenInitialized(Object object) {
        Validate.isTrue(object instanceof List<?>, "Must specify a string list");
        return new GemSocketsData((List<String>) object);
    }

    private String emptyGemSocketFormat, filledGemSocketFormat;

    @Override
    public void readTranslationFile(@NotNull ConfigurationSection translationFile) {

        // Up-to-date code
        Object configObject = translationFile.get("gem-sockets");
        if (configObject instanceof ConfigurationSection) {
            final ConfigurationSection config = (ConfigurationSection) configObject;
            emptyGemSocketFormat = config.getString("empty");
            filledGemSocketFormat = config.getString("filled");
        }

        // LEGACY CODE
        else {
            emptyGemSocketFormat = translationFile.getString("empty-gem-socket");
            filledGemSocketFormat = translationFile.getString("filled-gem-socket");
        }
    }

    @Override
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull GemSocketsData sockets) {

        // Append NBT Tags
        item.addItemTag(getAppliedNBT(sockets));

        // Edit Lore
        List<String> lore = new ArrayList<>();
        for (GemstoneData gem : sockets.getGemstones()) {
            String gemName = gem.getName();

            // Upgrades?
            if (item.getMMOItem().hasUpgradeTemplate()) {

                int iLvl = item.getMMOItem().getUpgradeLevel();
                if (iLvl != 0) {

                    Integer gLvl = gem.getLevel();

                    if (gLvl != null) {

                        int dLevel = iLvl - gLvl;

                        gemName = DisplayName.appendUpgradeLevel(gemName, dLevel);
                    }
                }
            }

            lore.add(filledGemSocketFormat.replace("{name}", gemName));
        }
        sockets.getEmptySlots().forEach(slot -> lore.add(emptyGemSocketFormat.replace("{name}", slot)));
        item.getLore().insert("gem-stones", lore);
    }

    @NotNull
    @Override
    public ArrayList<ItemTag> getAppliedNBT(@NotNull GemSocketsData sockets) {

        // Well its just a Json tostring
        ArrayList<ItemTag> ret = new ArrayList<>();
        ret.add(new ItemTag(getNBTPath(), sockets.toJson().toString()));

        // Thats it
        return ret;
    }

    @Override
    @NotNull
    public String getNBTPath() {
        return "MMOITEMS_GEM_STONES";
    }

    @Deprecated
    public void whenClicked(@NotNull EditionInventory inv, @NotNull InventoryClickEvent event) {
        if (event.getAction() == InventoryAction.PICKUP_ALL)
            new LegacyItemInputHandler(inv, ItemStats.GEM_SOCKETS).enable("Write in the chat the COLOR of the gem socket you want to add.");

        if (event.getAction() == InventoryAction.PICKUP_HALF) {
            if (inv.getEditedSection().contains(getPath())) {
                List<String> lore = inv.getEditedSection().getStringList("" + getPath());
                if (lore.size() < 1)
                    return;

                String last = lore.get(lore.size() - 1);
                lore.remove(last);
                inv.getEditedSection().set("" + getPath(), lore);
                inv.registerTemplateEdition();
                inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Successfully removed '" + last + ChatColor.GRAY + "'.");
            }
        }
    }

    @Deprecated
    public void whenInput(@NotNull EditionInventory inv, @NotNull String message, Object... info) {
        List<String> lore = inv.getEditedSection().contains(getPath()) ? inv.getEditedSection().getStringList("" + getPath()) : new ArrayList<>();
        lore.add(message);
        inv.getEditedSection().set("" + getPath(), lore);
        inv.registerTemplateEdition();
        inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + message + " successfully added.");
    }

    public void whenDisplayed(List<String> lore, Optional<GemSocketsData> statData) {

        if (statData.isPresent()) {
            lore.add(ChatColor.GRAY + "Current Value:");
            GemSocketsData data = statData.get();
            data.getEmptySlots().forEach(socket -> lore.add(ChatColor.GRAY + "* " + ChatColor.GREEN + socket + " Gem Socket"));

        } else
            lore.add(ChatColor.GRAY + "Current Value: " + ChatColor.RED + "No Sockets");

        lore.add("");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Click to add a gem socket.");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Right click to remove the socket.");
    }
}
