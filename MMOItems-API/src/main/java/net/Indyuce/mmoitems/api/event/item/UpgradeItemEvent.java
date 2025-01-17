package net.Indyuce.mmoitems.api.event.item;

import net.Indyuce.mmoitems.api.event.PlayerDataEvent;
import net.Indyuce.mmoitems.api.item.mmoitem.MMOItem;
import net.Indyuce.mmoitems.api.item.mmoitem.VolatileMMOItem;
import net.Indyuce.mmoitems.api.player.PlayerData;
import net.Indyuce.mmoitems.stat.component.builtin.composite.UpgradeComponent;
import org.bukkit.event.HandlerList;

public class UpgradeItemEvent extends PlayerDataEvent {
	private static final HandlerList handlers = new HandlerList();

	private final VolatileMMOItem consumable;
	private final MMOItem target;
	private final UpgradeComponent consumableData, targetData;

	/**
	 * Called when a player upgrades an item using a consumable
	 * 
	 * @param playerData
	 *            Player upgrading the item
	 * @param consumable
	 *            Consumable used to upgrade the item
	 * @param target
	 *            Item being upgraded
	 * @param consumableData
	 *            Upgrade info about the consumable
	 * @param targetData
	 *            Upgrade info about the target item
	 */
	public UpgradeItemEvent(PlayerData playerData, VolatileMMOItem consumable, MMOItem target, UpgradeComponent consumableData, UpgradeComponent targetData) {
		super(playerData);

		this.consumable = consumable;
		this.target = target;
		this.consumableData = consumableData;
		this.targetData = targetData;
	}

	public VolatileMMOItem getConsumable() {
		return consumable;
	}

	public MMOItem getTargetItem() {
		return target;
	}

	public UpgradeComponent getConsumableData() {
		return consumableData;
	}

	public UpgradeComponent getTargetData() {
		return targetData;
	}

	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}
}
