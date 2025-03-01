package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.annotation.VersionDependant;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.type.StringStat;
import net.Indyuce.mmoitems.util.MMOUtils;
import org.bukkit.Material;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.EquippableComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@VersionDependant(version = {1, 21, 2})
public class EquippableSlot extends StringStat {
    public EquippableSlot() {
        super("EQUIPPABLE_SLOT", Material.LEATHER_LEGGINGS, "Equippable Slot",
                new String[]{"Slot where the item is supposed to be equipped.", "Possible values are FEET, LEGS, CHEST, HEAD, HAND, OFFHAND.", "Setting this value will prevent your item from", "being used in other slots.", "Available only on MC 1.21.2+"}, new String[0]);

        setGemstoneTransferable(false);
    }

    @Nullable
    @Override
    public StringComponent read(ReadMMOItem mmoitem) {
        ItemMeta meta = mmoitem.getNBT().getItem().getItemMeta();
        if (!meta.hasEquippable()) return null;

        EquippableComponent comp = mmoitem.getNBT().getItem().getItemMeta().getEquippable();
        return new StringComponent(comp.getSlot().name());
    }

    @Override
    public void write(ItemStackBuilder builder, @NotNull StringComponent component) {
        EquippableComponent comp = builder.getMeta().getEquippable();
        EquipmentSlot slot = MMOUtils.friendlyValueOf(EquipmentSlot::valueOf, component.getValue(), "Could not find equipment slot with ID '%s'");
        comp.setSlot(slot);
        builder.getMeta().setEquippable(comp);
    }
}
