package net.Indyuce.mmoitems.stat.component;

import org.bukkit.ChatColor;

import java.util.List;

public class LoreWrapper {
    private final List<String> lore;
    private final String prefix = String.valueOf(ChatColor.GRAY);

    public LoreWrapper(List<String> lore) {
        this.lore = lore;
    }

    @Deprecated
    public void addLines(String... lines) {
        for (String line : lines) addLine(line);
    }

    public void addLine(String line) {
        lore.add(prefix + ChatColor.translateAlternateColorCodes('&', line));
    }

    public void addLines(Iterable<String> lines) {
        for (String line : lines) addLine(line);
    }
}
