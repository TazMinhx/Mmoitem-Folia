package net.Indyuce.mmoitems.input;

import io.lumine.mythic.lib.api.util.ui.FriendlyFeedbackCategory;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.input.provider.ChatInputProvider;
import net.Indyuce.mmoitems.gui.PluginInventory;
import net.Indyuce.mmoitems.gui.edition.EditionInventory;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.ChatColor;

@Deprecated
public class LegacyItemInputHandler  {

	/*
	 * saves the data about the edited data so the plugin can edit the
	 * corresponding stat. some stats have complex chat formats, so the object
	 * array allow to save more complex edition info
	 */
	private final EditionInventory inv;
	private final ItemStat stat;
	private final Object[] info;

	public LegacyItemInputHandler(EditionInventory inv, ItemStat stat, Object... info) {
		this.inv = inv;
		this.stat = stat;
		this.info = info;
	}

	public PluginInventory getInventory() {
		return inv;
	}

	public ItemStat getStat() {
		return stat;
	}

	public Object[] getData() {
		return info;
	}

	public void enable(String... message) {
		inv.getPlayer().closeInventory();

		inv.getPlayer().sendMessage(ChatColor.YELLOW + "" + ChatColor.STRIKETHROUGH + "-----------------------------------------------------");
		for (String line : message)
			inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + ChatColor.translateAlternateColorCodes('&', line));
		inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Type 'cancel' to abort editing.");

		// Default chat edition feature
		// TODO fix new ChatInputProvider(this);
		inv.getPlayer().sendTitle(ChatColor.GOLD + "" + ChatColor.BOLD + "Item Edition", "See chat.", 10, 40, 10);
	}

	public boolean processInput(String input) {
		try {

			// Perform WhenInput Operation
			stat.whenInput(inv, input, info);

			// Success
			return true;
		} catch (RuntimeException exception) {
			// Add message to the FFP
			if (!exception.getMessage().isEmpty()) { inv.getFFP().log(FriendlyFeedbackCategory.ERROR, exception.getMessage()); }

			// Log all
			inv.getFFP().sendTo(FriendlyFeedbackCategory.ERROR, inv.getPlayer());
			inv.getFFP().sendTo(FriendlyFeedbackCategory.FAILURE, inv.getPlayer());
			inv.getFFP().clearFeedback();

			// No success
			return false;
		}
	}

	public boolean shouldGoBack() {
		return true;
	}
}
