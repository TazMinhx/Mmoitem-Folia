package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.NBTItem;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.MMOItem;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.api.util.message.Message;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.data.DoubleData;
import net.Indyuce.mmoitems.stat.data.MaterialData;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import net.Indyuce.mmoitems.stat.type.extra.Upgradable;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

/**
 * See {@link CustomDurability} for useful comments
 *
 * @author indyuce
 */
@HasCategory(cat = "durability")
public class MaximumDurability extends IntegerStat implements ItemRestriction, GemStoneStat, Upgradable {
    public MaximumDurability() {
        super("MAX_DURABILITY", Material.SHEARS, "Maximum Custom Durability",
                "The amount of uses before your item becomes unusable/breaks.",
                new String[]{"!block", "all"});
    }

    @Override
    public void readTranslationFile(@NotNull ConfigurationSection legacyLanguageFile) {
        generalStatFormat = legacyLanguageFile.getString("durability");
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull IntegerComponent component) {

        int maxDurability = component.getValue();
        int currentDurability = builder.getMMOItem().hasData(ItemStats.CUSTOM_DURABILITY) ? (int) ((DoubleData) builder.getMMOItem().getData(ItemStats.CUSTOM_DURABILITY)).getValue() : maxDurability;

        writeIntToNbt(builder, component);

        // Display durability in lore here.
        String format = getGeneralStatFormat().replace("{max}", String.valueOf(maxDurability)).replace("{current}", String.valueOf(currentDurability));
        builder.getLore().insert("durability", format);
    }

    @Override
    public void whenPreviewed(@NotNull ItemStackBuilder item, @NotNull DoubleData currentData, @NotNull NumericStatFormula templateData) throws IllegalArgumentException {
        previewPlaceholderTodo(item);
    }

    @Override
    public void preprocess(@NotNull MMOItem item) {

        // If this has no Max Upgrade Data
        if (!item.hasData(ItemStats.MAX_DURABILITY)) {

            // What durability will it have?
            int base = 400;

            // I mean bruh
            if (item.hasData(ItemStats.MATERIAL)) {

                // Use vanilla max durability
                MaterialData data = (MaterialData) item.getData(ItemStats.MATERIAL);

                // Get mat
                Material mat = data.getMaterial();
                base = mat.getMaxDurability();
            }

            // Yea no
            if (base < 8)
                base = 400;

            // Set max dura
            item.setData(ItemStats.MAX_DURABILITY, new DoubleData(base));
            /*item.setData(ItemStats.CUSTOM_DURABILITY, new DoubleData(base));*/
        }
    }

    @Override
    public boolean canUse(RPGPlayer player, NBTItem item, boolean message) {

        /*
         * Items with no MMOITEMS_DURABILITY tag yet means that they still
         * have full durability
         */
        if (!item.hasTag("MMOITEMS_DURABILITY"))
            return true;

        if (item.getDouble(ItemStats.CUSTOM_DURABILITY.getNBTPath()) <= 0) {
            if (message) {
                Message.ZERO_DURABILITY.format(ChatColor.RED).send(player.getPlayer());
                player.getPlayer().playSound(player.getPlayer().getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1.5f);
            }
            return false;
        }
        return true;
    }
}
