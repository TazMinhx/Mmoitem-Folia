package net.Indyuce.mmoitems.input.provider;

import net.Indyuce.mmoitems.gui.Navigator;
import org.apache.commons.lang.Validate;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public abstract class PlayerInputProvider {
    protected final Player player;
    protected final Function<String, Boolean> callback;
    protected final Navigator navigator;

    protected boolean openBack;

    public PlayerInputProvider(Player player, @Nullable Navigator navigator, Function<String, Boolean> callback) {
        this.player = player;
        this.callback = callback;
        this.navigator = navigator;
    }

    public void enable(String... messages) {
        if (navigator != null) {
            navigator.setOnHold();
            player.closeInventory();
        }

        player.sendMessage(ChatColor.YELLOW + "" + ChatColor.STRIKETHROUGH + "-----------------------------------------------------");
        for (String message : messages) player.sendMessage(ChatColor.GRAY + message);
        player.sendMessage(ChatColor.GRAY + "Type 'cancel' to cancel.");
    }

    /**
     * Processes the player input, closes the edition process if needed and
     * opens the previously opened GUI if needed. This method is protected
     * because it should only be run by edition process classes.
     * For security this method should be called on the main server thread.
     *
     * @param input Player input
     */
    protected void registerInput(@NotNull String input) {
        Validate.isTrue(Bukkit.isPrimaryThread(), "Input must be registered on primary thread");

        // If input is 'cancel' just cancel
        Boolean res = true;
        if (input.equalsIgnoreCase("cancel")
                || input.equalsIgnoreCase("abort")
                || (res = callback.apply(input)) != null) {
            openBack = res;
            close();
        }
    }

    public void close() {
        whenClosed();

        if (openBack && navigator != null) {
            navigator.resetOnHold();
            navigator.openLast();
        }
    }

    public abstract void whenClosed();

    public static PlayerInputProvider input(Player player, Function<String, Boolean> callback) {
        return new ChatInputProvider(player, callback);
    }

    public static PlayerInputProvider input(Navigator navigator, Function<String, Boolean> callback) {
        return new ChatInputProvider(navigator, callback);
    }
}
