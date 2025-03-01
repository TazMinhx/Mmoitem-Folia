package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.NBTItem;
import io.lumine.mythic.lib.gson.JsonParser;
import io.lumine.mythic.lib.gson.JsonSyntaxException;
import io.lumine.mythic.lib.version.Sounds;
import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.api.util.message.Message;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.composite.SoulboundComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.StringComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.regex.Pattern;

@HasCategory(cat = "soulbound")
public class Soulbound extends ItemStat<SoulboundComponent> implements ItemRestriction {
    public Soulbound() {
        super("SOULBOUND", null);

        setComponentType(ObjectComponentType.init()
                .implementation(SoulboundComponent::new)
                .addField("UUID", StringComponentType.uuid().build())
                .addField("Name", StringComponentType.init().build())
                .addField("Level", NumberComponentType.decimal().build())
                .internal(true)
                .build()
        );
    }

    @Nullable
    @Override
    public SoulboundComponent read(ReadMMOItem mmoitem) {
        return readJsonFromNbt(mmoitem);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull SoulboundComponent component) {
        writeJsonToNbt(builder, component);

        // Lore stuff
        String formattedLoreTag = Message.SOULBOUND_ITEM_LORE.getFormatted()
                .replace("#player#", component.getName())
                .replace("#level#", MMOUtils.intToRoman(component.getLevel()));
        builder.getLore().insert("soulbound", formattedLoreTag.split(Pattern.quote("//")));
    }

    /*
    TODO default value
    @NotNull
    @Override
    public SoulboundData getClearStatData() {
        return new SoulboundData(UUID.fromString("df930b7b-a84d-4f76-90ac-33be6a5b6c88"), "gunging", 0);
    }
     */

    @Override
    public boolean canUse(RPGPlayer player, NBTItem item, boolean message) {
        if (item.hasTag(getNBTPath()) && !item.getString(getNBTPath()).contains(player.getPlayer().getUniqueId().toString()) && !player.getPlayer().hasPermission("mmoitems.bypass.soulbound")) {
            if (message) {
                int level = new JsonParser().parse(item.getString(getNBTPath())).getAsJsonObject().get("Level").getAsInt();
                Message.SOULBOUND_RESTRICTION.format(ChatColor.RED).send(player.getPlayer());
                player.getPlayer().playSound(player.getPlayer().getLocation(), Sounds.ENTITY_VILLAGER_NO, 1, 1.5f);
                player.getPlayer()
                        .damage(MMOItems.plugin.getLanguage().soulboundBaseDamage + level * MMOItems.plugin.getLanguage().soulboundPerLvlDamage);
            }
            return false;
        }
        return true;
    }
}
