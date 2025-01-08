package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.NBTItem;
import io.lumine.mythic.lib.api.util.AltChar;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.api.util.message.Message;
import net.Indyuce.mmoitems.gui.edition.EditionInventory;
import net.Indyuce.mmoitems.input.LegacyItemInputHandler;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.data.StringListData;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.apache.commons.lang.Validate;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@HasCategory(cat = "requirement")
public class Permission extends ItemStat<ArrayComponent<StringComponent>> implements ItemRestriction {
    public Permission() {
        super("PERMISSION", new String[]{"!block", "all"});

        // TODO permissions are separated by | in the nbt tag
        setComponentType(ArrayComponentType.arrayOf(StringComponentType.init().build())
                .icon(Material.OAK_SIGN)
                .name("Permission")
                .trimDescription("The permission needed to use this item.")
                .build());
    }

    @Nullable
    @Override
    public ArrayComponent<StringComponent> read(ReadMMOItem mmoitem) {
        return readStringSeparatedStringArray(mmoitem, "\\|");
    }

    public void whenClicked(@NotNull EditionInventory inv, @NotNull InventoryClickEvent event) {
        if (event.getAction() == InventoryAction.PICKUP_ALL)
            new LegacyItemInputHandler(inv, ItemStats.PERMISSION).enable("Write in the chat the permission you want your item to require.");

        if (event.getAction() == InventoryAction.PICKUP_HALF) {
            if (inv.getEditedSection().contains("permission")) {
                List<String> requiredPerms = inv.getEditedSection().getStringList("permission");
                if (requiredPerms.size() < 1)
                    return;

                String last = requiredPerms.get(requiredPerms.size() - 1);
                requiredPerms.remove(last);
                inv.getEditedSection().set("permission", requiredPerms.size() == 0 ? null : requiredPerms);
                inv.registerTemplateEdition();
                inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Successfully removed " + last + ".");
            }
        }
    }

    public void whenInput(@NotNull EditionInventory inv, @NotNull String message, Object... info) {
        Validate.isTrue(!message.contains("|"), "Your perm node must not contain any | symbol.");
        List<String> lore = inv.getEditedSection().contains("permission") ? inv.getEditedSection().getStringList("permission") : new ArrayList<>();
        lore.add(message);
        inv.getEditedSection().set("permission", lore);
        inv.registerTemplateEdition();
        inv.getPlayer().sendMessage(MMOItems.plugin.getPrefix() + "Permission successfully added.");
    }

    public void whenDisplayed(List<String> lore, Optional<StringListData> statData) {

        if (statData.isPresent()) {
            lore.add(ChatColor.GRAY + "Current Value:");
            StringListData data = (StringListData) statData.get();
            data.getList().forEach(el -> lore.add(ChatColor.GRAY + "* " + ChatColor.GREEN + el));

        } else
            lore.add(ChatColor.GRAY + "Current Value: " + ChatColor.RED + "None");

        lore.add("");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Click to add a compatible permission.");
        lore.add(ChatColor.YELLOW + AltChar.listDash + " Right click to remove the last permission.");
    }

    @Override
    public boolean canUse(RPGPlayer player, NBTItem item, boolean message) {
        String perm = item.getString("MMOITEMS_PERMISSION");
        if (!perm.equals("") && !player.getPlayer().hasPermission("mmoitems.bypass.item")
                && MMOItems.plugin.getConfig().getBoolean("permissions.items")) {
            String[] split = perm.split("\\|");
            for (String s : split)
                if (!player.getPlayer().hasPermission(s)) {
                    if (message) {
                        Message.NOT_ENOUGH_PERMS.format(ChatColor.RED).send(player.getPlayer());
                        player.getPlayer().playSound(player.getPlayer().getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1.5f);
                    }
                    return false;
                }
        }
        return true;
    }
}
