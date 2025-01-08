package net.Indyuce.mmoitems.comp.enchants;

import me.badbones69.crazyenchantments.Methods;
import me.badbones69.crazyenchantments.api.CrazyEnchantments;
import me.badbones69.crazyenchantments.api.objects.CEnchantment;
import net.Indyuce.mmoitems.api.item.build.ItemStackBuilder;
import net.Indyuce.mmoitems.api.item.mmoitem.ReadMMOItem;
import net.Indyuce.mmoitems.stat.component.builtin.SimpleComponent;
import net.Indyuce.mmoitems.stat.component.type.builtin.VoidComponentType;
import net.Indyuce.mmoitems.stat.type.ItemStat;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class CrazyEnchantsStat extends ItemStat<SimpleComponent<Map<CEnchantment, Integer>>> {

    /**
     * CrazyEnchants has no NBTTag where it stores enchant data.
     * Instead everything is stored in the item lore.
     * <p>
     * This class is an internal stat which makes sure crazy enchants
     * are loaded and added back to the item when building it again.
     */
    public CrazyEnchantsStat() {
        super("CRAZY_ENCHANTS", null);

        setComponentType(VoidComponentType.init()
                .internal(true)
                .build());
    }

    @Nullable
    @Override
    public SimpleComponent<Map<CEnchantment, Integer>> read(ReadMMOItem mmoitem) {
        Map<CEnchantment, Integer> enchants = CrazyEnchantments.getInstance().getEnchantments(mmoitem.getNBT().getItem());
        return enchants == null || enchants.isEmpty() ? null : new SimpleComponent<>(enchants);
    }

    /**
     * Rip off the {@link CrazyEnchantments#addEnchantments(ItemStack, Map)} method
     * https://github.com/badbones69/Crazy-Enchantments/blob/v1.8/plugin/src/main/java/me/badbones69/crazyenchantments/api/CrazyEnchantments.java
     */
    @Override
    public void write(ItemStackBuilder builder, @NotNull SimpleComponent<Map<CEnchantment, Integer>> component) {
        Map<CEnchantment, Integer> enchants = component.getValue();

        for (Map.Entry<CEnchantment, Integer> entry : enchants.entrySet()) {
            CEnchantment enchantment = entry.getKey();
            int level = entry.getValue();
            builder.getLore().insert(0, Methods.color(enchantment.getColor() + enchantment.getCustomName() + " " + CrazyEnchantments.getInstance().convertLevelString(level)));
        }
    }
}
