package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.composite.GemstoneComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.GemstonesComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.data.GemstoneData;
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

        setComponentType(ObjectComponentType.init()

                // No description needed, the UI directly skips the object level.
                .addField("Sockets", ArrayComponentType.arrayOf(StringComponentType.init().build()).build())

                // Gemstones part. It is internal
                .addField("Gemstones", ArrayComponentType.arrayOf(ObjectComponentType.init()
                                .implementation(GemstoneComponent::new)
                                .build())
                        .internal(true)
                        .build())

                .implementation(GemstonesComponent::new)
                .icon(Material.EMERALD)
                .name("Gem Sockets")
                .trimdesc("The amount of gem sockets naturally present on your item.")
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

        // TODO finish rewrite

        writeJsonToNbt(builder, component);

        // Lore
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
}
