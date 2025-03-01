package net.Indyuce.mmoitems.stat;

import io.lumine.mythic.lib.api.item.ItemTag;
import io.lumine.mythic.lib.api.item.NBTItem;
import io.lumine.mythic.lib.api.item.SupportedNBTTagValues;
import io.lumine.mythic.lib.version.Sounds;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.behaviour.ItemRestriction;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.NumberComponentType;
import net.Indyuce.mmoitems.stat.data.DoubleData;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import net.Indyuce.mmoitems.api.util.message.Message;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.data.DoubleData;
import net.Indyuce.mmoitems.stat.data.type.StatData;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import net.Indyuce.mmoitems.stat.type.GemStoneStat;
import net.Indyuce.mmoitems.stat.type.ItemRestriction;
import org.apache.commons.lang.Validate;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.meta.Damageable;
import org.jetbrains.annotations.NotNull;

@VersionDependant(version = {1, 20, 5})
@HasCategory(cat = "durability")
public class MaxItemDamage extends IntegerStat implements ItemRestriction {
    public MaxItemDamage() {
        super("MAX_ITEM_DAMAGE", new String[]{"all"});

        setComponentType(NumberComponentType.integer()
                .icon(Material.DAMAGED_ANVIL)
                .name("Maximum Vanilla Durability")
                .trimdesc("(Only available in 1.20.5+) Maximum amount of durability on your item. This works using vanilla durability and is much more stable than Custom Durability.")
                .build());

        setGemstoneTransferable(false);
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull IntegerComponent component) {
        Validate.isTrue(builder.getMeta() instanceof Damageable, "Item is not damageable");

        final int value = component.getValue();
        Validate.isTrue(value > 0, "Maximum durability must be positive");

        // Edit meta
        ((Damageable) builder.getMeta()).setMaxDamage(component.getValue());

        // Save in NBT
        writeIntToNbt(builder, component);
    }

    @Override
    public void whenPreviewed(@NotNull ItemStackBuilder item, @NotNull DoubleData currentData, @NotNull NumericStatFormula templateData) throws IllegalArgumentException {
        previewPlaceholderTodo(item);
    }

    @Override
    public boolean canUse(RPGPlayer player, NBTItem item, boolean message) {
        if (item.getItem().getItemMeta() instanceof Damageable) {
            Damageable meta = ((Damageable) item.getItem().getItemMeta());
            int maxDamage = meta.hasMaxDamage() ? meta.getMaxDamage() : item.getItem().getType().getMaxDurability();

            // Some "non-damageable" item metas appear to be Damageable in recent versions
            if (maxDamage == 0) return true;

            if (meta.getDamage() >= maxDamage) {
                if (message) {
                    Message.ZERO_DURABILITY.format(ChatColor.RED).send(player.getPlayer());
                    player.getPlayer().playSound(player.getPlayer().getLocation(), Sounds.ENTITY_VILLAGER_NO, 1, 1.5f);
                }
                return false;
            }
        }
        return true;
    }
}
