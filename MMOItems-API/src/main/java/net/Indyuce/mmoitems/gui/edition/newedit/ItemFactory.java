package net.Indyuce.mmoitems.gui.edition.newedit;

import io.lumine.mythic.lib.MythicLib;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class ItemFactory {
    private ItemStack item;
    private ItemMeta meta;

    /**
     * @see #of(Material)
     */
    private ItemFactory() {
        // Private constructor
    }

    public ItemFactory material(Material material) {
        this.item = new ItemStack(material);
        this.meta = item.getItemMeta();
        return this;
    }

    private void validateMaterial() {
        Validate.notNull(meta, "No material or invalid material");
    }

    public ItemFactory name(String name) {
        validateMaterial();
        meta.setDisplayName(MythicLib.plugin.parseColors(name));
        return this;
    }

    public ItemFactory lore(String... lore) {
        return lore(Arrays.asList(lore));
    }

    public ItemFactory lore(List<String> lore) {
        validateMaterial();
        meta.setLore(lore);
        return this;
    }


    public ItemStack build() {
        validateMaterial();
        item.setItemMeta(meta);
        return item;
    }

    public static ItemFactory of(Material mat) {
        return new ItemFactory().material(mat);
    }
}
