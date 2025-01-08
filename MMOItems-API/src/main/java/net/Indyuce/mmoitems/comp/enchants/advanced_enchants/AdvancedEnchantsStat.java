package net.Indyuce.mmoitems.comp.enchants.advanced_enchants;

import io.lumine.mythic.lib.util.annotation.BackwardsCompatibility;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.component.builtin.SimpleComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.VoidComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.advancedplugins.ae.api.AEAPI;
import org.apache.commons.lang.Validate;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * List of enchantments in an item yes
 */
public class AdvancedEnchantsStat extends ItemStat<SimpleComponent<Map<String, Integer>>> {
    private final Plugin aePlugin;
    private final String aeNamespace;

    public AdvancedEnchantsStat() {
        super("ADVANCED_ENCHANTS", new String[]{"!miscellaneous", "!block", "all"});

        aePlugin = Bukkit.getPluginManager().getPlugin("AdvancedEnchantments");
        Validate.notNull(aePlugin, "Could not find plugin AdvancedEnchants");
        aeNamespace = new NamespacedKey(aePlugin, "ignored").getNamespace();

        // TODO make it possible to register stats from the UI directly.

        setComponentType(VoidComponentType.init()
                .internal(true)
                //.setIcon(Material.EXPERIENCE_BOTTLE)
                //.setName("Advanced Enchants")
                //.trimLore("The enchants from AdvancedEnchants to be applied to this item. Use the following format for inputs: '[internal_name] [level]'")
                .build());
    }

    @Nullable
    @Override
    public SimpleComponent<Map<String, Integer>> read(ReadMMOItem mmoitem) {
        final ItemMeta meta = mmoitem.getNBT().getItem().getItemMeta();
        if (meta == null) return null;

        final SimpleComponent<Map<String, Integer>> enchants = new SimpleComponent<>(new HashMap<>());

        // Backwards compatibility
        for (String tag : mmoitem.getNBT().getTags()) {
            if (tag == null) continue;
            if (!tag.startsWith(LEGACY_AE_KEY_PREFIX)) continue;

            final String enchantTag = tag.substring(LEGACY_AE_KEY_PREFIX.length());
            final int lvl = mmoitem.getNBT().getInteger(tag);
            enchants.getValue().put(enchantTag, lvl);
        }

        for (NamespacedKey nsk : meta.getPersistentDataContainer().getKeys()) {
            if (!nsk.getNamespace().equals(aeNamespace)) continue;

            final String tag = nsk.getKey();
            if (!tag.startsWith(AE_KEY_PREFIX)) continue;

            final Integer lvlInteger = meta.getPersistentDataContainer().get(nsk, PersistentDataType.INTEGER);
            if (lvlInteger == null || lvlInteger == 0) continue;

            final String enchantTag = tag.substring(AE_KEY_PREFIX.length());
            enchants.getValue().put(enchantTag, lvlInteger);
        }

        // Not empty?
        return enchants.getValue().isEmpty() ? null : enchants;
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull SimpleComponent<Map<String, Integer>> component) {

        // Enchant the item
        component.getValue().forEach((ench, lvl) -> {

            // Skip trash
            if (ench == null || lvl == null || ench.isEmpty()) return;

            // Add lore and tag
            builder.getLore().insert(0, AEAPI.getEnchantLore(ench, lvl));
            builder.getMeta().getPersistentDataContainer().set(new NamespacedKey(aePlugin, AE_KEY_PREFIX + ench), PersistentDataType.INTEGER, lvl);
        });
    }

    private static final String AE_KEY_PREFIX = "ae_enchantment-";

    @BackwardsCompatibility(version = "i_love_this_plugin_sooooooooo_much_so_so_much")
    private static final String LEGACY_AE_KEY_PREFIX = "ae_enchantment;";
}
