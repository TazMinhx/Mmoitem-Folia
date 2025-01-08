package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.NBTItem;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.api.util.message.Message;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.GemStoneStat;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.component.type.builtin.ArrayComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.StringListStat;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;

import java.util.regex.Pattern;

@HasCategory(cat = "requirement")
public class RequiredClass extends StringListStat implements ItemRestriction, GemStoneStat {
    public RequiredClass() {
        super("REQUIRED_CLASS", Material.WRITABLE_BOOK, "Required Class",
                new String[]{"The class you need to", "profess to use your item."}, new String[]{"!block", "all"});

        // TODO fix old NBT syntax:
        // this should be self explanatory:
        //       ret.add(new ItemTag(getNBTPath(), String.join(", ", ((StringListData) data).getList())));

        setComponentType(ArrayComponentType.arrayOf(StringComponentType.init().build())
                .noExploration(true)
                .build());
    }

    @Override
    public boolean canUse(RPGPlayer player, NBTItem item, boolean message) {
        String requiredClass = item.getString(ItemStats.REQUIRED_CLASS.getNBTPath());
        if (!requiredClass.equals("") && !hasRightClass(player, requiredClass) && !player.getPlayer().hasPermission("mmoitems.bypass.class")) {
            if (message) {
                Message.WRONG_CLASS.format(ChatColor.RED).send(player.getPlayer());
                player.getPlayer().playSound(player.getPlayer().getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1.5f);
            }
            return false;
        }
        return true;
    }

    private boolean hasRightClass(RPGPlayer player, String requiredClass) {
        String name = ChatColor.stripColor(player.getClassName());

        for (String found : requiredClass.split(Pattern.quote(", ")))
            if (found.equalsIgnoreCase(name))
                return true;

        return false;
    }
}
