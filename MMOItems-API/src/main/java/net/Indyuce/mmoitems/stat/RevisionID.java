package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.util.MMOItemReforger;
import net.Indyuce.mmoitems.gui.edition.EditionInventory;
import net.Indyuce.mmoitems.gui.edition.RevisionInventory;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Regarding the auto updating of items
 *
 * @see RevisionInventory
 * @see MMOItemReforger
 */
@HasCategory(cat = "general")
public class RevisionID extends DoubleStat implements GemStoneStat {
    public RevisionID() {
        super("REVISION_ID", null);

        // make sure its only an int
        setComponentType(NumberComponentType.integer()
                .icon(Material.ITEM_FRAME)
                .name("Revision ID")
                .trimDescription("The Revision ID is used to determine if an item is outdated or not. You should increase this whenever you make changes to your item!\n\nThe updater is smart and will apply changes to the base stats of the item, keeping gemstones, upgrades and external modifiers intact.")
                .build());

        setDisplayInLore(false);
    }

    // TODO
    @Deprecated
    public void whenClicked(@NotNull EditionInventory inv, @NotNull InventoryClickEvent event) {
        new RevisionInventory(inv.getNavigator(), inv.getEdited()).open();
    }

    /*
    public void whenDisplayed(List<String> lore, Optional<NumericStatFormula> statData) {
        if (statData.isPresent()) {
            NumericStatFormula data = statData.get();
            lore.add(ChatColor.GRAY + "Current Revision ID: " + ChatColor.GREEN + ((int) data.getBase()));
        } else
            lore.add(ChatColor.GRAY + "Current Revision ID: " + ChatColor.GREEN + "1");

        lore.add("");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Left click to increase this value.");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Right click to decrease this value.");
    }
    */
}
