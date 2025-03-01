package net.Indyuce.mmoitems.input.provider;

import io.lumine.mythic.lib.gui.Navigator;
import net.Indyuce.mmoitems.MMOItems;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.function.Function;

public class ChatInputProvider extends PlayerInputProvider implements Listener {
    public ChatInputProvider(Navigator navigator, Function<String, Boolean> callback) {
        super(navigator.getMMOPlayerData().getPlayer(), navigator, callback);

        Bukkit.getPluginManager().registerEvents(this, MMOItems.plugin);
    }

    public ChatInputProvider(Player player, Function<String, Boolean> callback) {
        super(player, null, callback);

        Bukkit.getPluginManager().registerEvents(this, MMOItems.plugin);
    }

    @Override
    public void whenClosed() {
        HandlerList.unregisterAll(this);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void registerInput(AsyncPlayerChatEvent event) {
        if (event.getPlayer().equals(player)) {
            event.setCancelled(true);
            Bukkit.getScheduler().runTask(MMOItems.plugin, () -> registerInput(event.getMessage()));
        }
    }

    @EventHandler
    public void closeOnInvOpen(InventoryOpenEvent event) {
        if (event.getPlayer().equals(player)) close();
    }

    @EventHandler
    public void closeOnInvOpen(PlayerQuitEvent event) {
        if (event.getPlayer().equals(player)) close();
    }
}
