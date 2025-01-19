package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.GemstoneComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.GemstonesComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * In live items, this stat corresponds to the list of empty sockets on an item
 * contains two things: the list of empty sockets AND the list of applied gemstones.
 * <p>
 * It comes handy to keep both at the same place, because they are displayed at the
 * same location inside the item lore. They are also very strongly dependent on each
 * other, in any realistic scenario, it's hard to edit one without editing the other.
 *
 * @author Jules
 */
@HasCategory(cat = "gem_stones")
public class GemSockets extends ItemStat<GemstonesComponent> {
    public GemSockets() {
        super("GEM_SOCKETS", new String[]{"!gem_stone", "equipment", "ornament"});

        // No description needed, the UI directly skips the "gemsockets/gemstones" level.
        setComponentType(ObjectComponentType.init()

                .addField("EmptySlots", ArrayComponentType.arrayOf(StringComponentType.init().build())
                        .icon(Material.EMERALD)
                        .name("Gem Sockets")
                        .trimdesc("The amount of gem sockets naturally present on your item.")
                        .build())

                // Gemstones (internal) part
                .addField("Gemstones", ArrayComponentType.arrayOf(ObjectComponentType.init()
                                .implementation(GemstoneComponent::new)
                                .build())
                        .internal(true)
                        .build())

                .implementation(GemstonesComponent::new)
                .build());
    }

    @Nullable
    @Override
    public GemstonesComponent read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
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
    public void write(ItemStackBuilder builder, @NotNull GemstonesComponent component) {

        // Write to NBT
        writeJsonToNbt(builder, component);

        // Find upgrade level
        int itemLevel = builder.getMMOItem().hasUpgradeTemplate() ? builder.getMMOItem().getUpgradeLevel() : 0;

        List<String> lore = new ArrayList<>();

        // Applied gemstones
        for (GemstoneComponent gem : component.getGemstones()) {
            String gemName = gem.getName();

            // Upgrades?
            if (itemLevel != 0) {
                int gemLevel = gem.getLevel();
                if (gemLevel != 0) gemName = DisplayName.appendUpgradeLevel(gemName, itemLevel - gemLevel);
            }

            lore.add(filledGemSocketFormat.replace("{name}", gemName));
        }

        // Empty sockets
        for (StringComponent emptySocket : component.getSockets())
            lore.add(emptyGemSocketFormat.replace("{name}", emptySocket.toString()));

        builder.getLore().insert("gem-stones", lore);
    }

    @NotNull
    public static String getUncoloredGemSlot() {
        String s = MMOItems.plugin.getConfig().getString("gem-sockets.uncolored");
        return s == null ? "Uncolored" : s;
    }
}
