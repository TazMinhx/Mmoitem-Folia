package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.NBTItem;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import io.lumine.mythic.lib.api.item.SupportedNBTTagValues;
import io.lumine.mythic.lib.api.util.AltChar;
import io.lumine.mythic.lib.version.Sounds;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.edition.StatEdition;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.api.util.message.Message;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.type.StringListStat;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.regex.Pattern;

@HasCategory(cat = "requirement")
public class RequiredClass extends StringListStat implements ItemRestriction {
    public RequiredClass() {
        super("REQUIRED_CLASS",
                Material.WRITABLE_BOOK,
                "Required Class",
                "The class you need to profess to use your item.",
                new String[]{"!block", "all"});

        setGemstoneTransferable(false);
    }

    @Nullable
    @Override
    public ArrayComponent<StringComponent> read(ReadMMOItem mmoitem) {
        return readStringSeparatedStringArray(mmoitem, ", ");
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull ArrayComponent<StringComponent> component) {
        writeStringSeparatedStringArray(builder, component, ", ");
    }

    @Override
    public boolean canUse(RPGPlayer player, NBTItem item, boolean message) {
        String requiredClass = item.getString(getNBTPath());
        if (!requiredClass.equals("") && !hasRightClass(player, requiredClass) && !player.getPlayer().hasPermission("mmoitems.bypass.class")) {
            if (message) {
                Message.WRONG_CLASS.format(ChatColor.RED).send(player.getPlayer());
                player.getPlayer().playSound(player.getPlayer().getLocation(), Sounds.ENTITY_VILLAGER_NO, 1, 1.5f);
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
