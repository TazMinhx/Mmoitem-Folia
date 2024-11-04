package net.Indyuce.mmoitems.gui;

import net.Indyuce.mmoitems.api.player.PlayerData;
import org.apache.commons.lang3.Validate;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

public abstract class PluginInventory {
    protected final PlayerData playerData;
    protected final Player player;

    protected Navigator navigator;
    protected int page = 1;

    public PluginInventory(Navigator navigator) {
        this.playerData = navigator.getPlayerData();
        this.player = playerData.getPlayer();
        this.navigator = navigator;

        navigator.push(this);
    }

    public Navigator getNavigator() {
        return navigator;
    }

    public int getPage() {
        return page;
    }

    public Player getPlayer() {
        return player;
    }

    public PlayerData getPlayerData() {
        return playerData;
    }

    @NotNull
    public abstract Inventory getInventory();

    public abstract void whenClicked(InventoryClickEvent event);

    public void open() {
        Validate.isTrue(this == getNavigator().openLast(), "Opened an inventory that is not the last");
    }
}
