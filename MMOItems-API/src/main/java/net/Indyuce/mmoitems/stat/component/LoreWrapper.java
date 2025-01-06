package net.Indyuce.mmoitems.stat.component;

import org.apache.commons.lang.Validate;
import org.bukkit.ChatColor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LoreWrapper {
    private final List<String> lore;
    private final String prefix = String.valueOf(ChatColor.GRAY);

    private String buffer;

    public LoreWrapper(List<String> lore) {
        this.lore = lore;
    }

    public void clearBuffer() {
        buffer = null;
    }

    public void buffer(@NotNull String buffer) {
        Validate.isTrue(this.buffer == null, "Buffer is full");

        this.buffer = buffer;
    }

    public void releaseBuffer() {
        if (buffer != null) append("");
    }

    public void append(String line) {
        if (buffer == null) lore.add(prefix + ChatColor.translateAlternateColorCodes('&', line));
        else {
            lore.add(prefix + buffer + ChatColor.translateAlternateColorCodes('&', line));
            buffer = null;
        }
    }

    public void append(String... lines) {
        for (String line : lines) append(line);
    }

    public void append(Iterable<String> lines) {
        for (String line : lines) append(line);
    }
}
