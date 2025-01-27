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
import net.Indyuce.mmoitems.stat.annotation.TerminalComponentException;
import net.Indyuce.mmoitems.stat.category.StatCategory;
import net.Indyuce.mmoitems.stat.component.LoreWrapper;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.model.builtin.ArrayModel;
import net.Indyuce.mmoitems.stat.component.model.builtin.MapModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.MapComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import net.Indyuce.mmoitems.util.Pair;
import org.apache.commons.lang.Validate;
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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class ItemEdition extends EditionInventory {
    private static final int[] SLOTS = {19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43, 46, 47, 48, 49, 50, 51, 52};
    private static final NamespacedKey COMPONENT_KEY = new NamespacedKey(MMOItems.plugin, "component_key");
    private static final NamespacedKey NEW_ELEMENT = new NamespacedKey(MMOItems.plugin, "new_element");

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
        @Nullable
        final ItemStat<?> stat;
        @NotNull
        final String key;
        @Nullable
        final StatCategory category;
        @NotNull
        final ComponentType componentType;
        @Nullable
        Model<?> model;
        final boolean newElement;

        int page = 1;

        // Stat Component
        Entry(@NotNull ItemStat<?> stat, @Nullable Model<?> model) {
            this.stat = stat;
            this.key = stat.getId();
            this.category = stat.getCategory();
            this.componentType = stat.getComponentType();
            this.model = model;
            this.newElement = false;
        }

        // Any Component
        Entry(@NotNull String key, @NotNull ComponentType<?, ?> componentType, @Nullable Model<?> model) {
            this.stat = null;
            this.key = key;
            this.category = null;
            this.componentType = componentType;
            this.model = model;
            this.newElement = false;
        }

        // "Add New" entry
        Entry(@NotNull ComponentType<?, ?> componentType) {
            this.stat = null;
            this.key = "newItem";
            this.category = null;
            this.componentType = componentType;
            this.model = null;
            this.newElement = true;
        }
    }

    private List<Entry> findEntries(@Nullable Entry topmost) {

        // If topmost is null, we're not exploring any stat/component
        if (topmost == null)
            return new ArrayList<>(getEdited().getType().getAvailableStats()).stream()
                    .filter(stat -> stat.hasValidMaterial(getCachedItem()) && !stat.isInternal())
                    .map(stat -> new Entry(stat, template.getModels().get(stat)))
                    .collect(Collectors.toList());

        // If topmost is an object, explore its keys
        if (topmost.componentType instanceof ObjectComponentType)
            return ((ObjectComponentType) topmost.componentType).getChildrenTypes().stream()
                    .map(pair -> new Entry(pair.getKey(), pair.getValue(), topmost.model == null ? null : topmost.model.getModel(pair.getKey())))
                    .collect(Collectors.toList());

        if (topmost.componentType instanceof MapComponentType) {
            ComponentType subtype = ((MapComponentType<?>) topmost.componentType).getSubtype();
            List<Entry> entries = new ArrayList<>();

            // Collect existing entries
            if (topmost.model != null)
                for (Map.Entry<String, Model<?>> entry : ((MapModel<?>) topmost.model).getModels().entrySet())
                    entries.add(new Entry(entry.getKey(), subtype, entry.getValue()));

            // Add "new element" entry
            entries.add(new Entry(subtype));

            return entries;
        }

        // If topmost is an array, explore its elements
        if (topmost.componentType instanceof ArrayComponentType) {
            ComponentType subtype = ((ArrayComponentType<?>) topmost.componentType).getSubType();
            List<Entry> entries = new ArrayList<>();
            ArrayModel<?> arrayModel = (ArrayModel<?>) topmost.model;

            // Collect existing entries
            if (topmost.model != null)
                for (Pair<String, Model<?>> entry : arrayModel.getKeyedModels())
                    entries.add(new Entry(entry.getKey(), subtype, entry.getValue()));

            // Add "new element" entry
            entries.add(new Entry(subtype));

            return entries;
        }

        throw new TerminalComponentException(topmost.componentType);
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public void arrangeInventory() {

        Entry topmost = explored.isEmpty() ? null : explored.peek();
        int page = topmost == null ? downmostPage : topmost.page;
        List<Entry> entries = findEntries(topmost);

        // Bounds and counter
        int min = (page - 1) * SLOTS.length;
        int max = Math.min(page * SLOTS.length, entries.size());
        int slotc = 0;

        for (int j = min; j < max; j++) {
            Entry entry = entries.get(j);

            ItemStack item = entry.componentType.provideIcon(entry.model);
            ItemMeta meta = item.getItemMeta();
            VersionUtils.addEmptyAttributeModifier(meta);
            meta.addItemFlags(ItemFlag.values());
            meta.getPersistentDataContainer().set(COMPONENT_KEY, PersistentDataType.STRING, entry.key);

            // "Add New" entry
            if (entry.newElement) {
                meta.setDisplayName(ChatColor.GREEN + "Add New");
                meta.getPersistentDataContainer().set(NEW_ELEMENT, PersistentDataType.BOOLEAN, true);
            }

            // Normal entry
            else {

                meta.setDisplayName(ChatColor.GREEN + entry.componentType.provideName(entry.model));
                List<String> lore = new ArrayList<>();

                // Display stat category
                if (entry.category != null) {
                    lore.add(ChatColor.BLUE + entry.category.getLoreTag());
                }

                // Display component type lore
                List<String> statDesc = (List<String>) entry.componentType.provideDescription(entry.model);
                if (statDesc != null) {
                    lore.add("");
                    lore.addAll(MythicLib.plugin.parseColors(statDesc.stream().map(s -> ChatColor.GRAY + s).collect(Collectors.toList())));
                }

                // Display current value of main stat component
                try {
                    entry.componentType.editionUiDisplay(new LoreWrapper(lore), entry.model);
                } catch (Exception ignored) {
                    // Pass
                }

                // Lore action tags
                lore.add("");
                for (String loreActionTag : (List<String>) entry.componentType.getActionLoreTags())
                    lore.add(ChatColor.YELLOW + AltChar.listDash + " " + loreActionTag);

                meta.setLore(lore);
            }

            item.setItemMeta(meta);
            inventory.setItem(SLOTS[slotc++], item);
        }

        while (slotc < SLOTS.length) inventory.setItem(SLOTS[slotc++], NO_COMPONENT.get());
        inventory.setItem(6, BACK.get());
        inventory.setItem(27, page > 1 ? PREVIOUS_PAGE.get() : null);
        inventory.setItem(35, entries.size() > max ? NEXT_PAGE.get() : null);
    }

    private static Lazy<ItemStack> PREVIOUS_PAGE = Lazy.of(() -> ItemFactory.of(Material.ARROW).name("&aPrevious Page").build()), NEXT_PAGE = Lazy.of(() -> ItemFactory.of(Material.ARROW).name("&aNext Page").build()), BACK = Lazy.of(() -> ItemFactory.of(Material.BARRIER).name("&aBack").build()), NO_COMPONENT = Lazy.of(() -> ItemFactory.of(Material.GRAY_STAINED_GLASS_PANE).name("&c---").build());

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

        if (Objects.equals(item.getItemMeta().getDisplayName(), ChatColor.GREEN + "Next Page")) {
            Entry topmost = explored.isEmpty() ? null : explored.peek();
            if (topmost == null) downmostPage++;
            else topmost.page++;
            refreshInventory();
        }

        if (Objects.equals(item.getItemMeta().getDisplayName(), ChatColor.GREEN + "Previous Page")) {
            Entry topmost = explored.isEmpty() ? null : explored.peek();
            if (topmost == null) downmostPage--;
            else topmost.page--;
            refreshInventory();
        }

        if (Objects.equals(item.getItemMeta().getDisplayName(), ChatColor.GREEN + "Back")) {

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

        ///////////////////////////////////////////////////////////////////////
        //
        // Reading Entry
        //
        ///////////////////////////////////////////////////////////////////////

        // Check tag
        final String tag = item.getItemMeta().getPersistentDataContainer().get(COMPONENT_KEY, PersistentDataType.STRING);
        if (tag == null) return;

        // Exploration
        ItemStat<?> stat;
        Entry topmost;
        ComponentType<?, ?> ctype;
        Model<?> model;
        String key;
        boolean newElement;

        if (explored.isEmpty()) {
            stat = Objects.requireNonNull(MMOItems.plugin.getStats().get(tag.toUpperCase()), "No stat found with ID '" + tag + "'");

            // Check permission
            if (MMOItems.plugin.hasPermissions() && MMOItems.plugin.getLanguage().opStatsEnabled
                    && MMOItems.plugin.getLanguage().opStats.contains(stat.getId())
                    && !MMOItems.plugin.getVault().getPermissions().has((Player) event.getWhoClicked(), "mmoitems.edit.op")) {
                event.getWhoClicked().sendMessage(ChatColor.RED + "You are lacking permission to edit this stat.");
                return;
            }

            topmost = null;
            ctype = stat.getComponentType();
            model = template.getModels().get(stat);
            key = stat.getId().toLowerCase();
            newElement = false;

        } else {
            stat = null;
            topmost = explored.peek();

            ctype = topmost.componentType.getChildType(tag);
            model = topmost.model == null ? null : topmost.model.getModel(tag);
            key = "newItem";
            newElement = item.getItemMeta().getPersistentDataContainer().has(NEW_ELEMENT);
        }

        ///////////////////////////////////////////////////////////////////////
        //
        // Player Input and Exploration
        //
        ///////////////////////////////////////////////////////////////////////

        Bukkit.broadcastMessage(String.format("Clicked key='%s' ctype_terminal=%b ctype=%s model=%s", key, ctype.isTerminal(), String.valueOf(ctype), String.valueOf(model)));

        // "Add New" Button
        if (newElement) {

            // Add new element to map
            if (topmost.componentType instanceof MapComponentType) {
                // TODO support non-inputable map value types. there are none atm
                Validate.isTrue(ctype.isInputable(), "Non-inputable map value types are not supported yet");

                playerInputWrapper(input -> {
                    String[] firstSplit = input.split(" ", 2); // TODO edit splitter
                    Validate.isTrue(firstSplit.length == 2, "Invalid format");
                    String newKey = firstSplit[0];

                    Object fromInput = ctype.inputToConfig(firstSplit[1]); // Read input from player
                    getEditedSection().set(appendComponentPaths(newKey), fromInput); // Write to config
                    registerTemplateEdition(); // Register edition
                });
            }

            // Add new element to array
            else if (topmost.componentType instanceof ArrayComponentType) {

                String newKey = topmost.model == null ? "1" : ((ArrayModel) topmost.model).findNewKey();

                // If inputable OR terminal, input and add
                if (ctype.isInputable() || ctype.isTerminal()) {

                    playerInputWrapper(input -> {
                        Object fromInput = ctype.inputToConfig(input);

                        // List format
                        if (((ArrayComponentType<?>) topmost.componentType).isYmlListFormat()) {
                            String path = appendComponentPaths(null);
                            List<String> list = getEditedSection().getStringList(path);
                            list.add(String.valueOf(fromInput));
                            getEditedSection().set(path, list);
                        }

                        // Section format
                        else getEditedSection().set(appendComponentPaths(newKey), fromInput);

                        registerTemplateEdition();
                    });
                }

                // Otherwise, create and explore
                else {
                    //TODO support list format
                    getEditedSection().createSection(appendComponentPaths(newKey)); // Write to config
                    registerTemplateEdition();
                    callExploration(null, newKey, ctype, null);
                }
            }

            // Not implemented
            else throw new RuntimeException("Not implemented");
        }

        // Remove content
        else if (event.getClick() == ClickType.RIGHT) {
            getEditedSection().set(appendComponentPaths(key), null);
            registerTemplateEdition();
            player.sendMessage(ChatColor.GRAY + String.format("Successfully deleted %s", ((ComponentType) ctype).provideName(model)));
        }

        // Inputable Component
        else if (ctype.isInputable()) {

            // TODO remove last, input next for maps and dicts

            // Shift-left click: explore instead of input non-terminal inputable
            if (event.getClick() == ClickType.SHIFT_LEFT && !ctype.isTerminal() && model != null) {
                callExploration(stat, key, ctype, model);
            }

            // Simple player input
            else callSimplePlayerInput(key, ctype);
        }

        // Exploration
        else {
            callExploration(stat, key, ctype, model);
        }
    }

    @Override
    public void registerTemplateEdition() {
        super.registerTemplateEdition();

        // Update entries
        if (!explored.isEmpty()) {

            // Update first entry
            Entry entry = explored.get(0);
            Model<?> lastNonNullModel = getEdited().getModel(Objects.requireNonNull(entry.stat));
            entry.model = lastNonNullModel;

            // Update subsequent
            for (int i = 1; i < explored.size(); i++) {
                entry = explored.get(i);
                lastNonNullModel = (entry.model = lastNonNullModel == null ? null : lastNonNullModel.getModel(entry.key));
            }
        }
    }

    private void callExploration(ItemStat<?> stat, String key, ComponentType<?, ?> ctype, Model<?> model) {
        explored.push(stat != null ? new Entry(stat, model) : new Entry(key, ctype, model));
        refreshInventory();
    }

    private void callSimplePlayerInput(String key, ComponentType<?, ?> componentType) {
        playerInputWrapper(playerInput -> {
            Object fromInput = componentType.inputToConfig(playerInput); // Read input from player
            getEditedSection().set(appendComponentPaths(key), fromInput); // Write to config
            registerTemplateEdition(); // Register edition
        });
    }

    private void playerInputWrapper(Consumer<String> callback) {
        PlayerInputProvider.input(navigator, playerInput -> {
            try {
                callback.accept(playerInput);
                player.sendMessage("{item_edition_input_success}");
                return true;

            } catch (Exception exception) {
                player.sendMessage(ChatColor.RED + exception.getMessage());
                return false;
            }
        }).enable("{begin_input_edition}");
    }

    private String appendComponentPaths(@Nullable String lastKey) {
        StringBuilder fullPath = new StringBuilder();
        for (Entry entry : explored) {
            if (!fullPath.isEmpty()) fullPath.append(".");
            fullPath.append(ymlSnakeCaseFormat(entry.key));
        }

        if (lastKey != null) {
            if (!fullPath.isEmpty()) fullPath.append(".");
            fullPath.append(ymlSnakeCaseFormat(lastKey));
        }

        return fullPath.toString();
    }

    private String ymlSnakeCaseFormat(String input) {
        return input.replace("_", "-").toLowerCase();
    }
}