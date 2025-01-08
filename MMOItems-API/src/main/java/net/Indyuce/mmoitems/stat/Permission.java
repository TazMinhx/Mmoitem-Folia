package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.NBTItem;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.api.util.message.Message;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasCategory(cat = "requirement")
public class Permission extends ItemStat<ArrayComponent<StringComponent>> implements ItemRestriction {
    public Permission() {
        super("PERMISSION", new String[]{"!block", "all"});

        setComponentType(ArrayComponentType.arrayOf(StringComponentType.init().build())
                .icon(Material.OAK_SIGN)
                .name("Permission")
                .trimdesc("The permission needed to use this item.")
                .build());
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<StringComponent> component) {
        writeStringSeparatedStringArray(builder, component, "|");
    }

    @Nullable
    @Override
    public ArrayComponent<StringComponent> read(ReadMMOItem mmoitem) {
        return readStringSeparatedStringArray(mmoitem, "\\|");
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
