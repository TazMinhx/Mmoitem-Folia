package net.Indyuce.mmoitems.gui;

import io.lumine.mythic.lib.api.item.NBTItem;
import io.lumine.mythic.lib.api.util.AltChar;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.player.PlayerData;
import net.Indyuce.mmoitems.gui.edition.EditionInventory;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.apache.commons.lang3.Validate;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Stack;

public class Navigator implements Listener {
    private final Stack<PluginInventory> openedInventories = new Stack<>();
    private final PlayerData playerData;
    private final Player player;

    private Inventory lastBukkitOpened;
    private boolean closed, hold;

    public Navigator(Player player) {
        this(PlayerData.get(player));
    }

    public Navigator(@NotNull PlayerData playerData) {
        this.playerData = playerData;
        this.player = playerData.getPlayer();

        Bukkit.getPluginManager().registerEvents(this, MMOItems.plugin);
    }

    @NotNull
    public PlayerData getPlayerData() {
        return playerData;
    }

    @NotNull
    public void push(@NotNull PluginInventory inventory) {
        openedInventories.push(inventory);
    }

    public boolean isClosed() {
        return closed;
    }

    public void setOnHold() {
        Validate.isTrue(!hold, "Already on hold");
        hold = true;
    }

    public void resetOnHold() {
        Validate.isTrue(hold, "Not on hold");
        hold = false;
    }

    @Nullable
    public Inventory getLastBukkitOpened() {
        return lastBukkitOpened;
    }

    @NotNull
    public PluginInventory peek() {
        return openedInventories.peek();
    }

    @NotNull
    public <T extends PluginInventory> T peek(int topDownIndex, Class<T> expectedClass) {
        PluginInventory inv = openedInventories.get(openedInventories.size() - 1 - topDownIndex);
        Validate.isInstanceOf(expectedClass, inv, "Not the right class");
        return (T) inv;
    }

    /**
     * Opens the upmost inventory in the stack
     *
     * @return Upmost inventory in the navigator
     */
    @Nullable
    public PluginInventory openLast() {
        final PluginInventory upmost = openedInventories.peek();
        if (!playerData.getMMOPlayerData().isOnline()) return upmost;

        final Inventory bukkitInventory = upmost.getInventory(); // Generate Bukkit inventory
        lastBukkitOpened = bukkitInventory;

        // Only then we open the inventory on sync
        if (Bukkit.isPrimaryThread()) openToPlayer(bukkitInventory);
        else Bukkit.getScheduler().runTask(MMOItems.plugin, () -> openToPlayer(bukkitInventory));

        return upmost;
    }

    private void openToPlayer(@NotNull Inventory bukkitInventory) {

        // On hold so that closing current inventory does not close the navigator
        hold = true;

        playerData.getPlayer().openInventory(bukkitInventory);

        // Quit on hold
        hold = false;
    }

    /**
     * Pops upmost inventory and opens the second-in-order
     */
    @NotNull
    public PluginInventory popOpen() {
        openedInventories.pop();
        return openLast();
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!event.getPlayer().equals(player)) return;
        if (hold) return;

        // Trigger close
        close();
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!event.getWhoClicked().equals(player)) return;
        if (hold) return;

        PluginInventory inventory = openedInventories.peek();
        inventory.whenClicked(event);

        // TODO MOVE THIS OLD ASS CODE BLOCK SOMEWHERE ELSE

        // if inventory is edition inventory
        // then the player can click specific items
        ItemStack item = event.getCurrentItem();
        if (!(inventory instanceof EditionInventory) || event.getInventory() != event.getClickedInventory() || !MMOUtils.isMetaItem(item, false) || !item.getItemMeta().getDisplayName().startsWith(ChatColor.GREEN + ""))
            return;

        if (item.getItemMeta().getDisplayName().equals(ChatColor.GREEN + AltChar.fourEdgedClub + " Get the Item! " + AltChar.fourEdgedClub)) {

            // simply give the item if left click
            if (event.getAction() == InventoryAction.PICKUP_ALL) {
                for (ItemStack drop : player.getInventory().addItem(event.getInventory().getItem(4)).values())
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);

                // this refreshes the item if it's unstackable
                if (NBTItem.get(event.getInventory().getItem(4)).getBoolean("MMOITEMS_UNSTACKABLE")) {
                    ((EditionInventory) inventory).updateCachedItem();
                    event.getInventory().setItem(4, ((EditionInventory) inventory).getCachedItem());
                }
            }

            // reroll stats if right click
            else if (event.getAction() == InventoryAction.PICKUP_HALF) {
                for (ItemStack drop : player.getInventory().addItem(event.getInventory().getItem(4)).values())
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);

                ((EditionInventory) inventory).updateCachedItem();
                event.getInventory().setItem(4, ((EditionInventory) inventory).getCachedItem());
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (!event.getPlayer().equals(player)) return;

        close();
    }

    private void close() {
        Validate.isTrue(!closed, "Already closed");
        closed = true;

        InventoryCloseEvent.getHandlerList().unregister(this);
        InventoryClickEvent.getHandlerList().unregister(this);
        PlayerQuitEvent.getHandlerList().unregister(this);
    }
}
