package net.Indyuce.mmoitems.gui.edition;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.api.util.AltChar;
import io.lumine.mythic.lib.util.Lazy;
import io.lumine.mythic.lib.version.VersionUtils;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.template.MMOItemTemplate;
import net.Indyuce.mmoitems.gui.ItemBrowser;
import net.Indyuce.mmoitems.gui.Navigator;
import net.Indyuce.mmoitems.gui.edition.newedit.ItemFactory;
import net.Indyuce.mmoitems.input.provider.PlayerInputProvider;
import net.Indyuce.mmoitems.stat.behaviour.InternalStat;
import net.Indyuce.mmoitems.stat.category.StatCategory;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Stack;
import java.util.stream.Collectors;

public class ItemEdition extends EditionInventory {
    private static final int[] SLOTS = {19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43, 46, 47, 48, 49, 50, 51, 52};
    private static final NamespacedKey COMPONENT_KEY = new NamespacedKey(MMOItems.plugin, "component_key");

    private Stack<Entry> explored = new Stack<>();

    public ItemEdition(Navigator navigator, MMOItemTemplate template) {
        super(navigator, template, false);
    }

    public static ItemEdition of(Player player, MMOItemTemplate template) {
        ItemBrowser browser = ItemBrowser.of(player, template.getType());
        return new ItemEdition(browser.getNavigator(), template);
    }

    @Override
    public String getName() {
        return "Item Edition: " + getEdited().getId();
    }

    int downmostPage = 1;

    private static class Entry {
        final String key;
        final StatCategory category;
        final ComponentType ctype;
        final Model<?> model;

        int page = 1;

        private Entry(String key, StatCategory category, ComponentType<?, ?> ctype, Model<?> model) {
            this.key = key;
            this.category = category;
            this.ctype = ctype;
            this.model = model;
        }
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public void arrangeInventory() {

        Entry topmost = explored.isEmpty() ? null : explored.peek();
        int page = topmost == null ? downmostPage : topmost.page;

        List<Entry> entries = topmost != null ?

                // Explore current component
                ((ComponentType<?, ?>) topmost.ctype).getChildrenTypes().stream()
                        .map(pair -> new Entry(pair.getKey(), null, pair.getValue(), topmost.model == null ? null : topmost.model.getModel(pair.getKey())))
                        .collect(Collectors.toList()) :

                // Explore stats
                new ArrayList<>(getEdited().getType().getAvailableStats()).stream()
                        .filter(stat -> stat.getComponentType() != null)
                        .filter(stat -> stat.hasValidMaterial(getCachedItem()) && !(stat instanceof InternalStat))
                        .map(stat -> new Entry(stat.getId().toLowerCase(), stat.getCategory(), stat.getComponentType(), template.modernItemData.get(stat)))
                        .collect(Collectors.toList());

        // Bounds and counter
        int min = (page - 1) * SLOTS.length;
        int max = Math.min(page * SLOTS.length, entries.size());
        int slotc = 0;

        for (int j = min; j < max; j++) {
            Entry entry = entries.get(j);

            ItemStack item = entry.ctype.provideIcon(entry.model);
            ItemMeta meta = item.getItemMeta();
            meta.addItemFlags(ItemFlag.values());
            VersionUtils.addEmptyAttributeModifier(meta);
            meta.setDisplayName(ChatColor.GREEN + entry.ctype.provideName(entry.model));
            List<String> lore = new ArrayList<>();

            // Display stat category
            if (entry.category != null) {
                lore.add(0, "");
                lore.add(0, ChatColor.BLUE + entry.category.getLoreTag());
            }

            // Display component type lore
            List<String> statDesc = (List<String>) entry.ctype.provideDescription(entry.model);
            if (statDesc != null) {
                lore.addAll(MythicLib.plugin.parseColors(statDesc.stream().map(s -> ChatColor.GRAY + s).collect(Collectors.toList())));
                lore.add("");
            }

            // Display current value of main stat component
            try {
                entry.ctype.editionUiDisplay(new LoreWrapper(lore), entry.model);
                lore.add("");
            } catch (Exception ignored) {
                // Pass
            }

            // Lore action tags
            for (String loreActionTag : (List<String>) entry.ctype.getActionLoreTags())
                lore.add(ChatColor.YELLOW + AltChar.listDash + " " + loreActionTag);

            // Set NBT tag for exploration and edition
            meta.getPersistentDataContainer().set(COMPONENT_KEY, PersistentDataType.STRING, entry.key);

            meta.setLore(lore);
            item.setItemMeta(meta);
            inventory.setItem(SLOTS[slotc++], item);
        }

        while (slotc < SLOTS.length) inventory.setItem(SLOTS[slotc++], NO_COMPONENT.get());
        inventory.setItem(6, BACK.get());
        inventory.setItem(27, page > 1 ? PREVIOUS_PAGE.get() : null);
        inventory.setItem(35, entries.size() > max ? NEXT_PAGE.get() : null);
    }

    private static Lazy<ItemStack> PREVIOUS_PAGE = Lazy.of(() -> ItemFactory.of(Material.ARROW).name("&aPrevious Page").build()), NEXT_PAGE = Lazy.of(() -> ItemFactory.of(Material.ARROW).name("&aNext Page").build()), BACK = Lazy.of(() -> ItemFactory.of(Material.BARRIER).name("&aBack").build()), NO_COMPONENT = Lazy.of(() -> ItemFactory.of(Material.GRAY_STAINED_GLASS_PANE).name("&c- No Item Stat").build());

    /*
    private String pathSoFar() {
        StringBuilder s = new StringBuilder();
        for (TypedComponent comp : this.explored) {
            if (!s.isEmpty()) s.append(".");
            s.append(comp.path);
        }
        return s.toString();
    }
    */

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void whenClicked(InventoryClickEvent event) {
        event.setCancelled(true);
        if (event.getInventory() != event.getClickedInventory()) return;

        ItemStack item = event.getCurrentItem();
        if (!MMOUtils.isMetaItem(item, false) || event.getInventory().getItem(4) == null) return;

        if (item.getItemMeta().getDisplayName().equals(ChatColor.GREEN + "Next Page")) {
            Entry topmost = explored.isEmpty() ? null : explored.peek();
            if (topmost == null) downmostPage++;
            else topmost.page++;
            refreshInventory();
        }

        if (item.getItemMeta().getDisplayName().equals(ChatColor.GREEN + "Previous Page")) {
            Entry topmost = explored.isEmpty() ? null : explored.peek();
            if (topmost == null) downmostPage--;
            else topmost.page--;
            refreshInventory();
        }

        if (item.getItemMeta().getDisplayName().equals(ChatColor.GREEN + "Back")) {

            // Back to type browser
            if (explored.isEmpty()) {
                getNavigator().popOpen();
            }

            // Back to previous component
            else {
                explored.pop();
                refreshInventory();
            }
        }

        // Check tag
        final String tag = item.getItemMeta().getPersistentDataContainer().get(COMPONENT_KEY, PersistentDataType.STRING);
        if (tag == null) return;

        // Exploration
        ComponentType<?, ?> ctype;
        Model<?> model;
        String key;

        if (explored.isEmpty()) {
            ItemStat<?, ?> stat = Objects.requireNonNull(MMOItems.plugin.getStats().get(tag.toUpperCase()), "No stat found with ID '" + tag + "'");

            // Check permission
            if (MMOItems.plugin.hasPermissions() && MMOItems.plugin.getLanguage().opStatsEnabled
                    && MMOItems.plugin.getLanguage().opStats.contains(stat.getId())
                    && !MMOItems.plugin.getVault().getPermissions().has((Player) event.getWhoClicked(), "mmoitems.edit.op")) {
                event.getWhoClicked().sendMessage(ChatColor.RED + "You are lacking permission to edit this stat.");
                return;
            }

            ctype = stat.getComponentType();
            model = template.modernItemData.get(stat);
            key = stat.getId().toLowerCase();

        } else {
            Entry topmost = explored.peek();

            ctype = topmost.ctype.getChildType(tag);
            model = topmost.model == null ? null : topmost.model.getModel(tag);
            key = tag;
        }

        Bukkit.broadcastMessage("Clicked " + key + " " + ctype.isTerminal() + " " + ctype + " " + model);

        // Input handling
        if (ctype.isTerminal()) {

            // Right click basic
            if (event.getClick() == ClickType.RIGHT) {
                getEditedSection().set(appendComponentPaths(key), null);
                registerTemplateEdition();
                player.sendMessage(ChatColor.GRAY + String.format("Successfully deleted %s", ((ComponentType) ctype).provideName(model)));
                return;
            }

            // Left click basic input
            PlayerInputProvider.input(navigator, playerInput -> {
                try {

                    // Read input from player
                    Object fromInput = ctype.fromInput(playerInput);

                    // Write to config
                    getEditedSection().set(appendComponentPaths(key), fromInput);
                    registerTemplateEdition();

                    player.sendMessage("{item_edition_input_success}");
                    return true;

                } catch (Exception exception) {
                    player.sendMessage(ChatColor.RED + exception.getMessage());
                    return null;
                }
            }).enable("{begin_input_edition}");

        }

        // Exploration
        else {
            explored.push(new Entry(key, null, ctype, model));
            refreshInventory();
        }
    }

    private String appendComponentPaths(String lastKey) {
        StringBuilder fullPath = new StringBuilder();
        for (Entry entry : explored) {
            if (!fullPath.isEmpty()) fullPath.append(".");
            fullPath.append(entry.key.replace("_", "-"));
        }

        if (!fullPath.isEmpty()) fullPath.append(".");
        fullPath.append(lastKey.replace("_", "-"));

        return fullPath.toString();
    }
}