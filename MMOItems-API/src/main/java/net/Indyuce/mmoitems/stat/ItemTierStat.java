package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.ItemTier;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.gui.edition.EditionInventory;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.data.StringData;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.apache.commons.lang.Validate;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@HasCategory(cat = "rarity")
public class ItemTierStat extends StringStat implements GemStoneStat {
    public ItemTierStat() {
        super("TIER", Material.DIAMOND, "Item Tier",
                "The tier defines how rare your item is and what item is dropped when your item is deconstructed. Tiers can be edited in the 'tiers.yml' config file.",
                null);
    }

    @Deprecated
    public void whenApplied(@NotNull ItemStackBuilder item, @NotNull StringData data) {
        String path = data.toString().toUpperCase().replace("-", "_").replace(" ", "_");
        Validate.isTrue(MMOItems.plugin.getTiers().has(path), "Could not find item tier with ID '" + path + "'");

        ItemTier tier = MMOItems.plugin.getTiers().get(path);
        item.addItemTag(new ItemTag("MMOITEMS_TIER", path));
        item.getLore().insert(getPath(), getGeneralStatFormat().replace("{value}", tier.getName()));
    }

    @Deprecated
    public void whenInput(@NotNull EditionInventory inv, @NotNull String message, Object... info) {
        String format = message.toUpperCase().replace(" ", "_").replace("-", "_");
        Validate.isTrue(MMOItems.plugin.getTiers().has(format), "Couldn't find the tier called '" + format + "'.");

        inv.getEditedSection().set(getPath(), format);
        inv.registerTemplateEdition();
        inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Tier successfully changed to " + format + ".");
    }
}
