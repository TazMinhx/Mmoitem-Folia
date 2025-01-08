package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "gem_stones")
public class ItemTypeRestriction extends ItemStat<ArrayComponent<StringComponent>> {
    public ItemTypeRestriction() {
        super("ITEM_TYPE_RESTRICTION", new String[]{"gem_stone"});

        setComponentType(ArrayComponentType.arrayOf(StringComponentType.itemType().build())
                .icon(Material.EMERALD)
                .name("Item Type Restriction")
                .trimDescription("This option defines the item types on which your gem can be applied.")
                .build());

        setDisplayInLore(false);

        // TODO list of types // type categories. fix that
    }

    @Nullable
    @Override
    public ArrayComponent<StringComponent> read(ReadMMOItem mmoitem) {
        return readStringSeparatedStringArray(mmoitem, "\\,");
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<StringComponent> component) {
        writeStringSeparatedStringArray(builder, component, ",");
    }

    /*
    @Deprecated
    public void whenClicked(@NotNull EditionInventory inv, @NotNull InventoryClickEvent event) {

        if (event.getAction() == InventoryAction.PICKUP_ALL)
            new LegacyItemInputHandler(inv, ItemStats.ITEM_TYPE_RESTRICTION).enable("Write in the chat the item type you want your gem to support.",
                    "Supported formats: WEAPON or BLUNT, PIERCING, SLASHING, OFFHAND, EXTRA.");

        // if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
        // StatEdition.put(player, new StatEdition(type, path,
        // ItemStat.ITEM_TYPE_RESTRICTION, event.getInventory(), 2));
        // player.closeInventory();
        // PluginInventory.startChatEdition(player, player);
        // player.sendMessage(MMOItems.plugin.getPrefix() + "Write in the chat
        // the value you want to display in the lore.");
        // }
        //
        // if (event.getAction() == InventoryAction.DROP_ONE_SLOT)
        // if (config.getConfigurationSection(path).contains(getPath()))
        // if (config.getConfigurationSection(path + "." +
        // getPath()).contains("display")) {
        // inv.getEditedSection().set(path + "." + getPath() + ".display", null);
        // type.saveConfigFile(config, path);
        // new ItemEdition(player, type, path).open();
        // player.sendMessage(MMOItems.plugin.getPrefix() + "Successfully reset
        // the type restrictions display.");
        // }

        if (event.getAction() == InventoryAction.PICKUP_HALF)
            if (inv.getEditedSection().contains(getPath())) {
                List<String> list = inv.getEditedSection().getStringList("" + getPath());
                if (list.size() < 1)
                    return;

                String last = list.get(list.size() - 1);
                list.remove(last);
                inv.getEditedSection().set("" + getPath(), list.size() == 0 ? null : list);
                inv.registerTemplateEdition();
                inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Successfully removed " + last + ".");
            }
    }

    @Deprecated
    public void whenInput(@NotNull EditionInventory inv, @NotNull String message, Object... info) {
        // if (counter > 1) {
        // inv.getEditedSection().set(path + "." + getPath() + ".display",
        // message);
        // type.saveConfigFile(config, path);
        // new ItemEdition(player, type, path).open();
        // player.sendMessage(MMOItems.plugin.getPrefix() + "Type restrictions
        // display successfully changed to " + message + ChatColor.GRAY + ".");
        // return true;
        // }

        String format = message.toUpperCase().replace(" ", "_").replace("-", "_");
        Validate.isTrue(isValid(format), format
                + " is not a valid item type/set. You can enter WEAPON, BLUNT, PIERCING, SLASHING, OFFHAND, EXTRA, as well as other item types here: /mi list type.");

        List<String> list = inv.getEditedSection().contains(getPath()) ? inv.getEditedSection().getStringList("" + getPath()) : new ArrayList<>();
        list.add(format);
        inv.getEditedSection().set(getPath(), list);
        inv.registerTemplateEdition();
        inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Your gem now supports " + format + ".");
    }
    */

    private boolean isValid(String format) {
        if (format.equals("WEAPON"))
            return true;

        for (Type type : MMOItems.plugin.getTypes().getAll())
            if (type.getId().equals(format))
                return true;

        return false;
    }
}
