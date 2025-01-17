package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.MapComponent;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;

public class EnchantMapComponent extends MapComponent<IntegerComponent> {

    //region API

    public int getLevel(@NotNull Enchantment enchantment) {
        IntegerComponent found = super.asMap().get(enchantment.getKey().toString());
        return found == null ? 0 : found.getValue();
    }

    public void setLevel(@NotNull Enchantment enchantment, int level) {
        if (level == 0) super.asMap().remove(enchantment.getKey().toString());
        else super.asMap().put(enchantment.getKey().toString(), new IntegerComponent(level));
    }

    //endregion
}
